package lab21;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.common.TopicPartition;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Component;

/** How many events wait for a group? This number needs an alert, not the processor. */
@Component
public class Lag {
    private final KafkaAdmin settings;

    public Lag(KafkaAdmin settings) { this.settings = settings; }

    public long of(String group, String topic) throws ExecutionException, InterruptedException {
        try (var admin = Admin.create(settings.getConfigurationProperties())) {
            var topics = admin.describeTopics(List.of(topic)).allTopicNames().get();
            var partitions = topics.get(topic).partitions().stream()
                .collect(Collectors.toMap(p -> new TopicPartition(topic, p.partition()),
                    p -> OffsetSpec.latest()));
            var ends = admin.listOffsets(partitions).all().get();
            var read = admin.listConsumerGroupOffsets(group)
                .partitionsToOffsetAndMetadata().get();
            return ends.entrySet().stream().mapToLong(end -> {
                var position = read.get(end.getKey());         // Null: it read nothing here
                return end.getValue().offset() - (position == null ? 0 : position.offset());
            }).sum();
        }
    }
}

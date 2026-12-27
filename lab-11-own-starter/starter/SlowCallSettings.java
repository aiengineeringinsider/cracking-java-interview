package lab11;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** slow-calls.enabled and slow-calls.limit in application.yml */
@ConfigurationProperties("slow-calls")
public record SlowCallSettings(
    @DefaultValue("true") boolean enabled,
    @DefaultValue("100ms") Duration limit) {}

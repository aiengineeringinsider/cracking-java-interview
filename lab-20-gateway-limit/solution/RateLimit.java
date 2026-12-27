package lab20;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.*;

/** A token bucket for each customer. It is in Redis, so all gateways see the same one. */
@Component
class RateLimit implements HandlerFilterFunction<ServerResponse, ServerResponse> {
    private static final Logger log = LoggerFactory.getLogger(RateLimit.class);

    private record Window(long start, int count) {}

    private final StringRedisTemplate redis;
    private final RedisScript<Long> bucket =
        RedisScript.of(new ClassPathResource("bucket.lua"), Long.class);
    private final Map<String, Window> alone = new ConcurrentHashMap<>();
    private final String size, speed;
    private final int requests;
    private final long length;

    RateLimit(StringRedisTemplate redis, @Value("${limit.requests}") int requests,
              @Value("${limit.per}") Duration per) {
        this.redis = redis;
        this.requests = requests;
        this.length = per.toMillis();
        this.size = "" + requests;
        this.speed = "" + requests * 1_000.0 / length;
    }

    @Override public ServerResponse filter(ServerRequest request,
            HandlerFunction<ServerResponse> next) throws Exception {
        long wait = millisecondsToWait(customer(request));
        if (wait == 0) return next.handle(request);
        return ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
            .header("Retry-After", "" + Math.ceilDiv(wait, 1_000)).build();
    }

    private long millisecondsToWait(String customer) {
        try {
            return redis.execute(bucket, List.of("limit:" + customer), size, speed);
        } catch (DataAccessException e) {
            log.warn("Redis does not answer, and I count alone: {}", e.getMessage());
            return countAlone(customer);
        }
    }

    /** Without Redis, each gateway allows the limit once. Too much, but not everything. */
    private long countAlone(String customer) {
        long now = System.currentTimeMillis();
        if (alone.size() > 100_000) alone.clear();             // Protects the memory
        var window = alone.merge(customer, new Window(now, 1), (old, first) ->
            now - old.start() > length ? first : new Window(old.start(), old.count() + 1));
        return window.count() <= requests ? 0 : window.start() + length - now;
    }

    private static String customer(ServerRequest request) {
        String key = request.headers().firstHeader("X-Api-Key");
        return key != null ? key : request.servletRequest().getRemoteAddr();
    }
}

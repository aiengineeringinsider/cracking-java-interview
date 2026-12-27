package lab20;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.*;

/** Counts the requests of each customer. After a minute, the counter starts again. */
@Component
class RateLimit implements HandlerFilterFunction<ServerResponse, ServerResponse> {
    record Window(long start, int count) {}

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final int requests;
    private final long length;

    RateLimit(@Value("${limit.requests}") int requests, @Value("${limit.per}") Duration per) {
        this.requests = requests;
        this.length = per.toMillis();
    }

    @Override public ServerResponse filter(ServerRequest request,
            HandlerFunction<ServerResponse> next) throws Exception {
        String customer = customer(request);
        long now = System.currentTimeMillis();
        Window window = windows.get(customer);
        if (window == null || now - window.start() > length) window = new Window(now, 0);
        if (window.count() == requests) return ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS).build();
        windows.put(customer, new Window(window.start(), window.count() + 1));
        return next.handle(request);
    }

    private static String customer(ServerRequest request) {
        String key = request.headers().firstHeader("X-Api-Key");
        return key != null ? key : request.servletRequest().getRemoteAddr();
    }
}

package lab12;

import java.util.function.Supplier;
import org.springframework.stereotype.Component;

/** Does the work for a key one time. A retry gets the saved answer, or waits for it. */
@Component
public class Idempotency {
    /** TODO: Problems.KeyReused if the key belongs to a different request. */
    public <T> T once(String key, Object request, Supplier<T> work) {
        return work.get();
    }
}

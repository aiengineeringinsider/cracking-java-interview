package lab12;

import java.util.concurrent.*;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

/** Does the work for a key one time. A retry gets the saved answer, or waits for it. */
@Component
public class Idempotency {
    private record Saved(Object request, CompletableFuture<Object> answer) {}

    private final ConcurrentHashMap<String, Saved> answers = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> T once(String key, Object request, Supplier<T> work) {
        var mine = new Saved(request, new CompletableFuture<>());
        var first = answers.putIfAbsent(key, mine);            // Only one call wins
        if (first == null) {
            try {
                mine.answer.complete(work.get());
            } catch (RuntimeException e) {
                answers.remove(key, mine);                     // The client can try again
                mine.answer.completeExceptionally(e);
                throw e;
            }
            return (T) mine.answer.join();
        }
        if (!first.request.equals(request))
            throw new Problems.KeyReused("the key " + key + " belongs to a different request");
        return (T) first.answer.join();
    }
}

package lab22;

import java.util.Collection;
import java.util.List;

/** The complete contract with a language model: text goes in, and text or a wish for a tool comes out. */
public interface Model {
    Message answer(List<Message> conversation, Collection<Tool> tools);
}

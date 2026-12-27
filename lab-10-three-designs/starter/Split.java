package lab10;

import java.util.*;

/** How to divide an amount. The sum of the shares must be the amount. */
public interface Split {
    Map<String, Long> shares(long cents);

    /** The first persons pay one cent more, until the remainder is gone. */
    static Split equally(List<String> group) { throw new UnsupportedOperationException("TODO: equally"); }

    static Split exactly(Map<String, Long> shares) { return _ -> shares; }
}

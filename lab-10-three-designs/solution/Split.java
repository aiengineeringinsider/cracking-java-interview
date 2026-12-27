package lab10;

import java.util.*;

/** How to divide an amount. The sum of the shares must be the amount. */
public interface Split {
    Map<String, Long> shares(long cents);

    /** The first persons pay one cent more, until the remainder is gone. */
    static Split equally(List<String> group) {
        return cents -> {
            var shares = new LinkedHashMap<String, Long>();
            long rest = cents % group.size();
            for (var person : group)
                shares.put(person, cents / group.size() + (rest-- > 0 ? 1 : 0));
            return shares;
        };
    }

    static Split exactly(Map<String, Long> shares) { return _ -> shares; }
}

package lab09;

import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/** The price of a delivery. This class knows no country. */
@Service
public class ShippingService {
    private final Map<String, ShippingRule> rules;

    /** Spring gives all rules that it finds. Two rules for one country stop the start. */
    public ShippingService(List<ShippingRule> rules) {
        this.rules = rules.stream()
            .collect(Collectors.toMap(ShippingRule::country, rule -> rule));
    }

    public long cents(Parcel parcel) {
        var rule = rules.get(parcel.country());
        if (rule == null)
            throw new IllegalArgumentException("no rule for " + parcel.country()
                + ", only for " + new TreeSet<>(rules.keySet()));
        return rule.cents(parcel);
    }
}

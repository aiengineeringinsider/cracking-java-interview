package lab09;

import org.springframework.stereotype.Component;

@Component
class Germany implements ShippingRule {
    @Override public String country() { return "DE"; }

    @Override public long cents(Parcel parcel) {
        return parcel.kilos() <= 2 ? 499 : 899;
    }
}

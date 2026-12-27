package lab09;

import org.springframework.stereotype.Component;

@Component
class Norway implements ShippingRule {
    @Override public String country() { return "NO"; }

    @Override public long cents(Parcel parcel) {
        return 4_900 + 500L * parcel.kilos();
    }
}

package lab09;

import org.springframework.stereotype.Component;

@Component
class Brazil implements ShippingRule {
    @Override public String country() { return "BR"; }

    @Override public long cents(Parcel parcel) {
        long tax = parcel.valueCents() / 5;
        return 2_000 + 900L * parcel.kilos() + tax;
    }
}

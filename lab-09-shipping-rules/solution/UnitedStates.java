package lab09;

import org.springframework.stereotype.Component;

@Component
class UnitedStates implements ShippingRule {
    @Override public String country() { return "US"; }

    @Override public long cents(Parcel parcel) {
        long customs = parcel.valueCents() > 80_000 ? 3_000 : 0;
        return 1_500 + 700L * parcel.kilos() + customs;
    }
}

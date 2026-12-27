package lab09;

import org.springframework.stereotype.Service;

/** The price of a delivery. TODO: a new country must not need a change in this class. */
@Service
public class ShippingService {
    public long cents(Parcel parcel) {
        long price;
        if (parcel.country().equals("NO")) {
            price = 4_900 + 500L * parcel.kilos();
        } else if (parcel.country().equals("DE")) {
            if (parcel.kilos() <= 2) price = 499;
            else price = 899;
        } else if (parcel.country().equals("US")) {
            price = 1_500 + 700L * parcel.kilos();
            if (parcel.valueCents() > 80_000) price += 3_000;
        } else if (parcel.country().equals("BR")) {
            price = 2_000 + 900L * parcel.kilos() + parcel.valueCents() / 5;
        } else {
            throw new IllegalArgumentException("unknown country");
        }
        return price;
    }
}

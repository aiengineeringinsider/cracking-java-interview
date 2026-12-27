package lab09;

/** The price for one country. Each rule is a Spring bean. */
public interface ShippingRule {
    String country();

    long cents(Parcel parcel);
}

package lab09;

import static org.junit.jupiter.api.Assertions.*;

import java.util.logging.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class ShippingServiceTest {
    private static final Logger SPRING = Logger.getLogger("org.springframework");
    static { SPRING.setLevel(Level.OFF); }            // One test breaks the start on purpose

    private static class Japan implements ShippingRule {
        @Override public String country() { return "JP"; }
        @Override public long cents(Parcel parcel) { return 1_000L * parcel.kilos(); }
    }

    private static class SecondGermany implements ShippingRule {
        @Override public String country() { return "DE"; }
        @Override public long cents(Parcel parcel) { return 1; }
    }

    private static long cents(Parcel parcel, Class<?>... more) {
        try (var spring = new AnnotationConfigApplicationContext()) {
            spring.register(ShippingApp.class);
            for (var rule : more) spring.registerBean(rule);
            spring.refresh();
            return spring.getBean(ShippingService.class).cents(parcel);
        }
    }

    @ParameterizedTest
    @CsvSource({"NO,3,0,6400", "DE,2,0,499", "DE,3,0,899", "US,1,80000,2200", "US,1,80001,5200",
        "BR,2,10000,5800"})
    void thePricesStayTheSame(String country, int kilos, long value, long expected) {
        assertEquals(expected, cents(new Parcel(country, kilos, value)));
    }

    @Test void anErrorNamesTheKnownCountries() {
        var error = assertThrows(IllegalArgumentException.class, () -> cents(new Parcel("XX", 1, 0)));
        assertEquals("no rule for XX, only for [BR, DE, NO, US]", error.getMessage());
    }

    @Test void aNewCountryIsOneNewClass() {
        assertEquals(4_000, cents(new Parcel("JP", 4, 0), Japan.class));
    }

    @Test void twoRulesForOneCountryStopTheStart() {
        Throwable cause = assertThrows(RuntimeException.class,
            () -> cents(new Parcel("NO", 1, 0), SecondGermany.class));
        while (cause.getCause() != null) cause = cause.getCause();     // The first cause names the country
        assertTrue(cause.getMessage().contains("DE"), cause.getMessage());
    }
}

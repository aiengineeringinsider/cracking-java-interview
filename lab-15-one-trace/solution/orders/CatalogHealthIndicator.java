package lab15.orders;

import org.springframework.boot.health.contributor.*;
import org.springframework.stereotype.Component;

/** Adds "catalog" to /actuator/health. */
@Component
class CatalogHealthIndicator implements HealthIndicator {
    private final CatalogClient catalog;

    CatalogHealthIndicator(CatalogClient catalog) { this.catalog = catalog; }

    @Override public Health health() {
        try {
            catalog.book("health");
            return Health.up().build();
        } catch (RuntimeException e) {
            return Health.down(e).build();
        }
    }
}

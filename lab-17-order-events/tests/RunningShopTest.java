package lab17;

import static org.awaitility.Awaitility.await;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/** The shop as it runs in production. Nobody calls the relay. */
@SpringBootTest(classes = OrdersApp.class)
@Import(Containers.class)
class RunningShopTest {
    @Autowired Shop shop;
    @Autowired JdbcClient db;

    @Test void theRelayRunsByItself() {
        for (int i = 0; i < 3; i++) shop.place("emma");
        await().atMost(Duration.ofSeconds(10)).until(() ->
            db.sql("select copies from sales where isbn = 'emma'").query(Integer.class).optional().orElse(0) == 3);
    }
}

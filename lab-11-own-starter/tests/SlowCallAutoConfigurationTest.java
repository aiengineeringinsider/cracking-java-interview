package lab11;

import static org.assertj.core.api.Assertions.*;

import java.time.Duration;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.*;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.*;

class SlowCallAutoConfigurationTest {
    static class Shop {                                        // A class of the application
        @Watched public String slow() throws InterruptedException { Thread.sleep(80); return "done"; }
        @Watched public String fast() { return "done"; }
        @Watched public String broken() throws InterruptedException {
            Thread.sleep(80);
            throw new IllegalStateException("no paper");
        }
        public String notWatched() throws InterruptedException { Thread.sleep(80); return "done"; }
    }
    static class Plain {}

    private static final List<String> REPORTS = Collections.synchronizedList(new ArrayList<>());

    @Configuration static class Beans {
        @Bean Shop shop() { return new Shop(); }
        @Bean Plain plain() { return new Plain(); }
    }
    @Configuration static class OwnReporter {
        @Bean SlowCalls ownReporter() {
            return (method, time) -> REPORTS.add(method + (time.toMillis() >= 75 ? "" : " with a wrong time"));
        }
    }

    private final ApplicationContextRunner library = new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(SlowCallAutoConfiguration.class))
        .withPropertyValues("slow-calls.limit=40ms").withUserConfiguration(Beans.class);
    private final ApplicationContextRunner application = library.withUserConfiguration(OwnReporter.class);

    SlowCallAutoConfigurationTest() { REPORTS.clear(); }

    @Test void reportsASlowCallAndKeepsTheResult() {
        application.run(spring -> {
            assertThat(spring.getBean(Shop.class).slow()).isEqualTo("done");
            assertThat(REPORTS).containsExactly("slow");
        });
    }

    @Test void isSilentForFastCallsAndForOtherMethods() {
        application.run(spring -> {
            var shop = spring.getBean(Shop.class);
            shop.fast();
            shop.notWatched();
            assertThat(REPORTS).isEmpty();
            shop.slow();
            assertThat(REPORTS).containsExactly("slow");
        });
    }

    @Test void reportsASlowCallThatFailsAndKeepsTheException() {
        application.run(spring -> {
            assertThatThrownBy(() -> spring.getBean(Shop.class).broken()).isInstanceOf(IllegalStateException.class)
                .hasMessage("no paper");
            assertThat(REPORTS).containsExactly("broken");
        });
    }

    @Test void theLimitIsASetting() {
        application.withPropertyValues("slow-calls.limit=20s").run(spring -> {
            assertThat(spring.getBean(SlowCallSettings.class).limit()).isEqualTo(Duration.ofSeconds(20));
            spring.getBean(Shop.class).slow();
            assertThat(REPORTS).isEmpty();
        });
    }

    @Test void hasAReporterOfItsOwn() {
        library.run(spring -> {
            assertThat(spring).hasSingleBean(SlowCalls.class);
            spring.getBean(Shop.class).slow();                 // Writes a warning into the log
        });
    }

    @Test void theReporterOfTheApplicationWins() {
        application.run(spring -> {
            assertThat(spring).hasSingleBean(SlowCalls.class).hasBean("ownReporter");
            assertThat(spring).hasSingleBean(SlowCallSettings.class);
        });
    }

    @Test void oneSettingSwitchesItOff() {
        library.withPropertyValues("slow-calls.enabled=false").run(spring -> {
            assertThat(spring).doesNotHaveBean(SlowCalls.class);
            assertThat(AopUtils.isAopProxy(spring.getBean(Shop.class))).isFalse();
        });
    }

    @Test void changesOnlyTheWatchedBeans() {
        library.run(spring -> {
            assertThat(AopUtils.isAopProxy(spring.getBean(Shop.class))).isTrue();
            assertThat(AopUtils.isAopProxy(spring.getBean(Plain.class))).isFalse();
        });
    }

    @EnableAutoConfiguration @Import({Beans.class, OwnReporter.class}) static class RealApplication {}

    @Test void springBootFindsTheLibraryByItself() throws InterruptedException {
        try (var spring = new SpringApplicationBuilder(RealApplication.class).web(WebApplicationType.NONE)
                .run("--slow-calls.limit=40ms", "--logging.level.root=warn", "--spring.main.banner-mode=off")) {
            spring.getBean(Shop.class).slow();
            assertThat(REPORTS).containsExactly("slow");
        }
    }
}

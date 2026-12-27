package lab11;

import java.lang.System.Logger.Level;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/** The file META-INF/spring/...AutoConfiguration.imports has the name of this class. */
@AutoConfiguration
@ConditionalOnBooleanProperty(name = "slow-calls.enabled", matchIfMissing = true)
@EnableConfigurationProperties(SlowCallSettings.class)
public class SlowCallAutoConfiguration {
    @Bean @ConditionalOnMissingBean                    // The bean of the application wins
    SlowCalls slowCalls() {
        return (method, time) -> System.getLogger("slow-calls")
            .log(Level.WARNING, "{0} needed {1} ms", method, time.toMillis());
    }

    @Bean static WatchedBeans watchedBeans(ObjectProvider<SlowCalls> slowCalls,
            ObjectProvider<SlowCallSettings> settings) {       // static: before all others
        return new WatchedBeans(slowCalls, settings);
    }
}

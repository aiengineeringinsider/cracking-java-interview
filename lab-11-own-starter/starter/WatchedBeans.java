package lab11;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;

/** Puts a proxy in front of each bean that has a method with @Watched. */
final class WatchedBeans implements BeanPostProcessor {
    WatchedBeans(ObjectProvider<SlowCalls> slowCalls,
        ObjectProvider<SlowCallSettings> settings) {}

    @Override public Object postProcessAfterInitialization(Object bean, String name) {
        return bean;                                   // TODO: a proxy that measures the time
    }
}

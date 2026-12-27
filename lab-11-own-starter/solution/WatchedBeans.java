package lab11;

import java.time.Duration;
import java.util.Arrays;
import org.aopalliance.intercept.*;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;

/** Puts a proxy in front of each bean that has a method with @Watched. */
final class WatchedBeans implements BeanPostProcessor {
    // Providers: this object starts before the normal beans, and asks for them later
    private final ObjectProvider<SlowCalls> slowCalls;
    private final ObjectProvider<SlowCallSettings> settings;

    WatchedBeans(ObjectProvider<SlowCalls> slowCalls,
            ObjectProvider<SlowCallSettings> settings) {
        this.slowCalls = slowCalls;
        this.settings = settings;
    }

    @Override public Object postProcessAfterInitialization(Object bean, String name) {
        boolean watched = Arrays.stream(bean.getClass().getMethods())
            .anyMatch(method -> method.isAnnotationPresent(Watched.class));
        if (!watched) return bean;
        var proxy = new ProxyFactory(bean);
        proxy.setProxyTargetClass(true);               // A subclass: no interface is necessary
        proxy.addAdvice((MethodInterceptor) this::measure);
        return proxy.getProxy();
    }

    private Object measure(MethodInvocation call) throws Throwable {
        if (!call.getMethod().isAnnotationPresent(Watched.class)) return call.proceed();
        long start = System.nanoTime();
        try {
            return call.proceed();
        } finally {                                            // Also after an exception
            var time = Duration.ofNanos(System.nanoTime() - start);
            if (time.compareTo(settings.getObject().limit()) > 0)
                slowCalls.getObject().report(call.getMethod().getName(), time);
        }
    }
}

// java @target/lab-11 examples/ch11/Around.java
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.context.annotation.*;

static class Reports {
    String monthly(int month) { return "report " + month; }
}

@Aspect static class Log {
    @Around("bean(reports)")                           // The pointcut: which calls
    Object log(ProceedingJoinPoint call) throws Throwable {     // The advice: what to do there
        IO.println("before " + call.getSignature().getName() + Arrays.toString(call.getArgs()));
        try { return call.proceed(); }                 // Without this line, nothing runs
        finally { IO.println("after"); }
    }
}

@Configuration @EnableAspectJAutoProxy static class App {
    @Bean Reports reports() { return new Reports(); }
    @Bean Log log() { return new Log(); }
}

void main() {
    try (var spring = new AnnotationConfigApplicationContext(App.class)) {
        var reports = spring.getBean(Reports.class);
        IO.println(reports.monthly(3));
        IO.println(reports.getClass() == Reports.class);
    }
    // => before monthly[3]
    // => after
    // => report 3
    // => false
}

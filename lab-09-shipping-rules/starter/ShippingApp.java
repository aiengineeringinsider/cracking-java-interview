package lab09;

import org.springframework.context.annotation.*;

/** Spring finds each class with @Component or @Service in this package. */
@Configuration
@ComponentScan
public class ShippingApp {}

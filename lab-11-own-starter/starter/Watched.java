package lab11;

import java.lang.annotation.*;

/** The library reports each slow call of this method. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Watched {}

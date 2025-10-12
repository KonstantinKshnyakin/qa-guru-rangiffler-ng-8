package guru.qa.rangiffler.tests.e2e.jupiter.annotation;

import java.lang.annotation.*;

@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ApiLogin {

    boolean setupBrowser() default true;
}

package guru.qa.rangiffler.tests.e2e.jupiter.annotation;

public @interface TUsers {
    int quantity() default 0;

    TUsDetails[] userDetails() default {};
}

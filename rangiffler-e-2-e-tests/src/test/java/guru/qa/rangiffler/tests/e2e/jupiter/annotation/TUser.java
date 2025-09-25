package guru.qa.rangiffler.tests.e2e.jupiter.annotation;

import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.Images;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface TUser {
    String username() default "";

    String password() default "";

    Countries country() default Countries.RU;

    Images avatar() default Images.DOG_AVATAR;

    TPhoto[] photos() default {};

    TUsers friends() default @TUsers;

    TUsers incomeInvite() default @TUsers;

    TUsers outcomeInvite() default @TUsers;

    TUsers allPeople() default @TUsers;
}
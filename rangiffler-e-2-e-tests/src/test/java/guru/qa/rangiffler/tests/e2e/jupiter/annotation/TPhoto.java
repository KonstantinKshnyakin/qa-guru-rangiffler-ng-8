package guru.qa.rangiffler.tests.e2e.jupiter.annotation;


import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.Images;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface TPhoto {

  Countries countryCode() default Countries.US;

    Images image() default Images.CALIFORNIA_PHOTO;

  String description() default "";

  int likes() default 0;
}

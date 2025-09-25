package guru.qa.rangiffler.tests.e2e.jupiter.annotation.label;

import io.qameta.allure.Feature;
import org.junit.jupiter.api.Tag;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Tag("Travel")
@Feature("Travel")
public @interface FeatureTravel {
}

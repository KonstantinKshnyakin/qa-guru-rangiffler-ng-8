package guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta;

import guru.qa.rangiffler.tests.e2e.jupiter.extension.ApiLoginExtension;
import guru.qa.rangiffler.tests.e2e.jupiter.extension.BrowserExtension;
import guru.qa.rangiffler.tests.e2e.jupiter.extension.GuiceExtension;
import guru.qa.rangiffler.tests.e2e.jupiter.extension.UserExtension;
import io.qameta.allure.Epic;
import io.qameta.allure.junit5.AllureJunit5;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@ExtendWith({
    GuiceExtension.class,
    BrowserExtension.class,
    AllureJunit5.class,
    UserExtension.class,
    ApiLoginExtension.class
})
@Inherited
@Epic("WEB")
@Tag("WEB")
public @interface WebTest {
}
package guru.qa.rangiffler.tests.e2e.test.web.auth;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureAuth;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.WebTest;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.web.page.MainPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static guru.qa.rangiffler.tests.e2e.utils.Generator.genUsername;

@FeatureAuth
@WebTest
@DisplayName("[WEB] Авторизация")
public class LoginPageTest {

    @Test
    @DisplayName("[WEB] Проверка неуспешной авторизации с незарегистрированным пользователем")
    void shouldUserLoginWithBadCredentialsTest() {
        MainPage.open()
            .clickLoginButton()
            .fillLoginForm(genUsername(), "BAD")
            .clickSignInAndError()
            .checkError("Неверные учетные данные пользователя");
    }

    @Test
    @TUser
    @DisplayName("[WEB] Проверка успешной авторизации")
    void shouldUserSuccessAuthenticationTest(TestUser user) {
        MainPage.open()
            .clickLoginButton()
            .fillLoginForm(user.getUsername(), user.getPassword())
            .clickSignInAndSuccess()
            .checkThatPageLoaded();
    }
}
package guru.qa.rangiffler.tests.e2e.test.web.auth;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureAuth;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.WebTest;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.web.page.MainPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static guru.qa.rangiffler.tests.e2e.utils.Generator.genPassword;
import static guru.qa.rangiffler.tests.e2e.utils.Generator.genUsername;

@FeatureAuth
@WebTest
@DisplayName("[WEB] Регистрация")
public class RegistrationPageTest {

    @TUser
    @Test
    @DisplayName("[WEB] Проверка регистрации на существующий username")
    void shouldNotRegisterUserWithExistingUsernameTest(TestUser user) {
        MainPage.open()
            .clickRegisterButton()
            .fillRegisterForm(user.getUsername(), user.getPassword(), user.getPassword())
            .clickSingUpAndError()
            .checkError("Username `" + user.getUsername() + "` already exists");
    }

    @Test
    @DisplayName("[WEB] Проверка регистрации с разными паролями")
    void shouldShowErrorIfPasswordAndConfirmPasswordAreNotEqualTest() {
        String newUsername = genUsername();
        String password = "12345";

        MainPage.open()
            .clickRegisterButton()
            .fillRegisterForm(newUsername, password, "bad password submit")
            .clickSingUpAndError()
            .checkError("Passwords should be equal");
    }

    @Test
    @DisplayName("[WEB] Проверка регистрации с паролем 2 символа")
    void shouldShowErrorIfPasswordAndConfirmMinLengthPasswordTest() {
        String newUsername = genUsername();
        String password = genPassword(1, 2);

        MainPage.open()
            .clickRegisterButton()
            .fillRegisterForm(newUsername, password, password)
            .clickSingUpAndError()
            .checkError("Allowed password length should be from 3 to 12 characters");
    }

    @Test
    @DisplayName("[WEB] Проверка регистрации с паролем 13 символов")
    void shouldShowErrorIfPasswordAnd5ConfirmMaxLengthPasswordTest() {
        String newUsername = genUsername();
        String password = genPassword(13, 14);

        MainPage.open()
            .clickRegisterButton()
            .fillRegisterForm(newUsername, password, password)
            .clickSingUpAndError()
            .checkError("Allowed password length should be from 3 to 12 characters");
    }
}

package guru.qa.rangiffler.tests.e2e.web.page;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import javax.annotation.Nonnull;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class RegisterPage extends BasePage<RegisterPage> {

    private final SelenideElement usernameInput = $("input[name='username']");
    private final SelenideElement passwordInput = $("input[name='password']");
    private final SelenideElement passwordSubmitInput = $("input[name='passwordSubmit']");
    private final SelenideElement singUpButton = $("button[type='submit']");
    private final SelenideElement errorContainer = $(".form__error");

    @Nonnull
    @Step("Заполнить страницу регистрации: username: {0}, password: {1}, submit password: {2}")
    public RegisterPage fillRegisterForm(String login, String password, String passwordSubmit) {
        setUsername(login);
        setPassword(password);
        setPasswordSubmit(passwordSubmit);
        return this;
    }

    @Nonnull
    @Step("Установить username: {0}")
    public RegisterPage setUsername(String username) {
        usernameInput.setValue(username);
        return this;
    }

    @Nonnull
    @Step("Установить пароль: {0}")
    public RegisterPage setPassword(String password) {
        passwordInput.setValue(password);
        return this;
    }

    @Nonnull
    @Step("Установить подтверждение пароля: {0}")
    public RegisterPage setPasswordSubmit(String password) {
        passwordSubmitInput.setValue(password);
        return this;
    }

    @Nonnull
    @Step("Нажать на кнопку 'SIGN UP'")
    public RegisterPage clickSingUpAndError() {
        singUpButton.click();
        return this;
    }

    @Override
    @Nonnull
    @Step("Проверить загрузку страницы")
    public RegisterPage checkThatPageLoaded() {
        usernameInput.should(visible);
        passwordInput.should(visible);
        passwordSubmitInput.should(visible);
        return this;
    }

    @Nonnull
    @Step("Проверить ошибку: {error}")
    public RegisterPage checkError(String error) {
        errorContainer.shouldHave(text(error));
        return this;
    }
}

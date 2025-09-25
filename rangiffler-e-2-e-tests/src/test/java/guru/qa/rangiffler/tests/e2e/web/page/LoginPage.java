package guru.qa.rangiffler.tests.e2e.web.page;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;

import javax.annotation.Nonnull;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

public class LoginPage extends BasePage<LoginPage> {

    private final SelenideElement usernameInput = $("input[name='username']");
    private final SelenideElement passwordInput = $("input[name='password']");
    private final SelenideElement submitButton = $("button[type='submit']");
    private final SelenideElement errorContainer = $(".form__error");

    public static LoginPage open() {
        Allure.step("Открыть страницу логина", () -> {
            Selenide.open(CFG.authUrl() + "/login");
        });
        return new LoginPage();
    }

    @Nonnull
    @Step("Заполнить форму авторизации: username: {0}, password: {1}")
    public LoginPage fillLoginForm(String login, String password) {
        setUsername(login);
        setPassword(password);
        return this;
    }

    @Nonnull
    @Step("Заполнить username: {0}")
    public LoginPage setUsername(String username) {
        usernameInput.setValue(username);
        return this;
    }

    @Nonnull
    @Step("Заполнить password: {0}")
    public LoginPage setPassword(String password) {
        passwordInput.setValue(password);
        return this;
    }

    @Nonnull
    @Step("Нажать кнопку войти")
    public LoginPage clickSignInAndError() {
        submitButton.click();
        return this;
    }

    @Nonnull
    @Step("Нажать кнопку войти")
    public MyTravelsPage clickSignInAndSuccess() {
        submitButton.click();
        return new MyTravelsPage();
    }

    @Nonnull
    @Step("Проверить ошибку: {error}")
    public LoginPage checkError(String error) {
        errorContainer.shouldHave(text(error));
        return this;
    }

    @Override
    @Nonnull
    @Step("Проверить загрузку страницы")
    public LoginPage checkThatPageLoaded() {
        usernameInput.should(visible);
        passwordInput.should(visible);
        return this;
    }
}

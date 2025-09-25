package guru.qa.rangiffler.tests.e2e.web.page;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.tests.e2e.web.component.Header;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;

import javax.annotation.Nonnull;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;

public class MainPage extends BasePage<MainPage> {

    protected final Header header = new Header();
    private final SelenideElement loginButton = $x("//button[text()='Login']");
    private final SelenideElement registerButton = $x("//a[text()='Register']");

    public static MainPage open() {
        Allure.step("Открыть главную страницу", () -> {
            Selenide.open("/");
        });
        return new MainPage();
    }

    @Override
    @Nonnull
    @Step("Проверить загрузку страницы")
    public MainPage checkThatPageLoaded() {
        loginButton.click();
        header.getRoot().should(visible);
        return this;
    }

    @Step("Кликнуть по кнопке 'Login'")
    public LoginPage clickLoginButton() {
        loginButton.click();
        return new LoginPage();
    }

    @Step("Кликнуть по кнопке 'Register'")
    public RegisterPage clickRegisterButton() {
        registerButton.click();
        return new RegisterPage();
    }
}

package guru.qa.rangiffler.tests.e2e.web.component;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.tests.e2e.web.page.LoginPage;
import guru.qa.rangiffler.tests.e2e.web.page.MainPage;
import io.qameta.allure.Step;

import javax.annotation.Nonnull;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;

public class Header extends BaseComponent<Header> {

    public Header() {
        super($("#root header"));
    }

    private final SelenideElement mainPageLink = root.$("a[href*='/main']");
    private final SelenideElement menuBtn = root.$("button");
    private final SelenideElement menu = $("ul[role='menu']");
    private final ElementsCollection menuItems = menu.$$("li");

    @Step("Sign out")
    @Nonnull
    public LoginPage signOut() {
        menuBtn.click();
        menuItems.find(text("Sign out")).click();
        return new LoginPage();
    }

    @Step("Go to main page")
    @Nonnull
    public MainPage toMainPage() {
        mainPageLink.click();
        return new MainPage();
    }
}

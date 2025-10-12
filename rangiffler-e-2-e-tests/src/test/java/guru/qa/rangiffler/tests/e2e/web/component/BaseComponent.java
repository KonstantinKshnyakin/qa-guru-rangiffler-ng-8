package guru.qa.rangiffler.tests.e2e.web.component;

import com.codeborne.selenide.SelenideElement;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public abstract class BaseComponent<T extends BaseComponent<T>> {

    protected final SelenideElement root;

    public BaseComponent(SelenideElement root) {
        this.root = root;
    }

    @Nonnull
    public SelenideElement getRoot() {
        return root;
    }
}

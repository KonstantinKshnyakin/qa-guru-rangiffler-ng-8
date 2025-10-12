package guru.qa.rangiffler.tests.e2e.web.page;

import guru.qa.rangiffler.tests.e2e.jupiter.model.ScreenDiffResult;
import io.qameta.allure.Step;
import org.junit.jupiter.api.Assertions;

import javax.annotation.ParametersAreNonnullByDefault;
import java.awt.image.BufferedImage;

import static guru.qa.rangiffler.tests.e2e.jupiter.extension.ScreenShotTestExtension.CHECK_SCREENSHOT;

@ParametersAreNonnullByDefault
public abstract class BasePage<T extends BasePage<?>> {

    public abstract T checkThatPageLoaded();

    @Step("Проверяем скриншот")
    protected void checkScreenshot(BufferedImage expImage, BufferedImage actImage) {
        ScreenDiffResult booleanSupplier = new ScreenDiffResult(expImage, actImage);
        Assertions.assertFalse(booleanSupplier, CHECK_SCREENSHOT);
    }
}

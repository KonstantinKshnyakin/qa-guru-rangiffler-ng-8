package guru.qa.rangiffler.tests.e2e.test.web.travel;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ScreenShotTest;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TPhoto;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.WebTest;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.Images;
import guru.qa.rangiffler.tests.e2e.web.page.MyTravelsPage;
import org.junit.jupiter.api.DisplayName;

import java.awt.image.BufferedImage;

@ApiLogin
@FeatureTravel
@WebTest
@DisplayName("[WEB] Карта")
class StatisticTest {

    @TUser(
        photos = {
            @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO, likes = 1),
            @TPhoto(countryCode = Countries.US, image = Images.CALIFORNIA_PHOTO, likes = 2),
            @TPhoto(countryCode = Countries.DE, image = Images.CHINA_PHOTO, likes = 3),
        }
    )
    @DisplayName("[WEB] Проверка добавления фотокарточки на карту")
    @ScreenShotTest(value = "image/expected_map.png")
    void userPhotoTest(BufferedImage expected) {
        MyTravelsPage.open()
            .checkWorldMapScreenshot(expected);
    }
}




package guru.qa.rangiffler.tests.e2e.test.web.travel;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TPhoto;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.WebTest;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.Images;
import guru.qa.rangiffler.tests.e2e.web.page.MyTravelsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@ApiLogin
@FeatureTravel
@WebTest
@DisplayName("[WEB] Удаление фотокарточки")
class DeletePhotoTest {

    @TUser(
        photos = @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO)
    )
    @Test
    @DisplayName("[WEB] Проверка удаления фотокарточки")
    void shouldDeletePhotoCardTest() {
        MyTravelsPage.open()
            .clickDeleteCardButton()
            .shouldDeletePostAlert("Post deleted");
    }
}

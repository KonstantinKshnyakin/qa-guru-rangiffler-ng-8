package guru.qa.rangiffler.tests.e2e.test.web.travel;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.WebTest;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.web.page.MyTravelsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@ApiLogin
@FeatureTravel
@WebTest
@DisplayName("[WEB] Путешествия")
public class AddPhotoTest {

    @TUser
    @Test
    @DisplayName("[WEB] Проверка создания карточки без фотографии")
    void shouldAddCardWithoutPhotoTest() {
        MyTravelsPage.open()
            .clickAddPhotoButton()
            .clickSavePhotoButton()
            .checkPhotoError("Please upload an image");
    }

    @TUser
    @Test
    @DisplayName("[WEB] Проверка успешного создания карточки с фотографией")
    void shouldSuccessAddCardTest() {
        MyTravelsPage.open()
            .addPhoto("image/California.jpg", "us", "test");
    }
}

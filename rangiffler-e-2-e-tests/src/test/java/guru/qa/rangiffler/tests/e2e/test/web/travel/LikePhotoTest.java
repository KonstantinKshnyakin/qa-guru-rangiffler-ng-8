package guru.qa.rangiffler.tests.e2e.test.web.travel;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.*;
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
@DisplayName("[WEB] Лайки")
class LikePhotoTest {

    @TUser(
        friends = @TUsers(
            quantity = 1,
            userDetails = @TUsDetails(photos = @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO))
        )
    )
    @Test
    @DisplayName("[WEB] Проверка успешной установки лайка")
    void shouldLikePhotoTest() {
        MyTravelsPage.open()
            .clickWithFriendsButton()
            .clickLikeButton()
            .checkLikeAlert("Post was succesfully liked")
            .checkLikeCount("1");
    }

    @TUser(
        friends = @TUsers(
            quantity = 1,
            userDetails = @TUsDetails(photos = @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO))
        )
    )
    @Test
    @DisplayName("[WEB] Проверка успешного снятия лайка с фото")
    void shouldDislikePhotoTest() {
        MyTravelsPage.open()
            .clickWithFriendsButton()
            .clickLikeButton()
            .checkLikeAlert("Post was succesfully liked")
            .clickLikeButton()
            .checkLikeCount("0");
    }
}

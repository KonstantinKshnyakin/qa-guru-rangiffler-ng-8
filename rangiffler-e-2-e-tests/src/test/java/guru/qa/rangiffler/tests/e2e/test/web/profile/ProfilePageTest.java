package guru.qa.rangiffler.tests.e2e.test.web.profile;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureProfile;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.WebTest;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.web.page.MyProfilePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static guru.qa.rangiffler.tests.e2e.utils.Generator.*;

@ApiLogin
@FeatureProfile
@WebTest
@DisplayName("[WEB] Обновление пользователя")
class ProfilePageTest {

    @TUser
    @Test
    @DisplayName("[WEB] Проверка отображения данных пользователя")
    void shouldCurrentUserInfoTest(TestUser user) {
        MyProfilePage.open()
            .pageHeaderShouldBeVisible()
            .usernameShouldBe(user.getUsername())
            .firstnameShouldBe(user.getFirstname())
            .lastnameShouldBe(user.getLastname())
            .locationNameShouldBe(user.getCountry().getName())
            .locationFlagShouldBe(user.getCountry().getFlag())
            .avatarShouldBe(user.getAvatar());
    }

    @TUser
    @Test
    @DisplayName("[WEB] Проверка успешного обновления пользователя")
    void shouldUpdateUserTest() {
        MyProfilePage.open()
            .setFirstname(genFirstname())
            .setLastname(genLastname())
            .setLocation(Countries.CN.getCode())
                .setAvatar("image/defaultAvatar.png")
                .saveChanges()
                .checkSuccessTitle("Your profile is successfully updated");
    }


    @TUser
    @Test
    @DisplayName("[WEB] Обновление пользователя - FirstName 51 символ")
    void shouldUpdateUserWithFirstName51Test() {
        MyProfilePage.open()
            .setFirstname(genPassword(51, 52))
            .setLastname(genLastname())
            .setLocation(Countries.CN.getCode())
                .setAvatar("image/defaultAvatar.png")
                .saveChanges()
                .checkErrorFirstnameTitle("First name length has to be not longer that 50 symbols");
    }

    @TUser
    @Test
    @DisplayName("[WEB] Обновление пользователя - Password 101 символ")
    void shouldUpdateUserWithPassword101Test() {
        MyProfilePage.open()
            .setFirstname(genUsername())
            .setLastname(genPassword(101, 102))
            .setLocation(Countries.CN.getCode())
                .setAvatar("image/defaultAvatar.png")
                .saveChanges()
                .checkErrorLastnameTitle("Surname length has to be not longer that 100 symbols");

    }
}

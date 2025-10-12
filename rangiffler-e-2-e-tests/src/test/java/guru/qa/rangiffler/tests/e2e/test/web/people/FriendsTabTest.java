package guru.qa.rangiffler.tests.e2e.test.web.people;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.WebTest;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.web.page.PeoplePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@ApiLogin
@FeaturePeople
@WebTest
@DisplayName("[WEB] Список друзей")
class FriendsTabTest {

    @TUser(friends = @TUsers(quantity = 3))
    @Test
    @DisplayName("[WEB] Проверка отображения списка друзей")
    void shouldFriendsListTest(TestUser user) {
        PeoplePage.open()
            .openFriendsTab()
            .usersShouldBeContainsExactInTable(user.getFriends());
    }

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения друзей пользователя с фильтрацией по username")
    void shouldFriendsWithUsernameFilterTest(TestUser user) {
        TestUser friend = user.getFriends().getFirst();
        PeoplePage.open()
            .openFriendsTab()
            .search(friend.getUsername())
            .usersShouldBeContainsExactInTable(friend);
    }

    @TUser(friends = @TUsers(quantity = 3))
    @Test
    @DisplayName("[WEB] Проверка получения друзей пользователя с фильтрацией по firstname")
    void shouldFriendsWithFirstnameFilterTest(TestUser user) {
        TestUser friend = user.getFriends().getFirst();
        PeoplePage.open()
            .openFriendsTab()
            .search(friend.getFirstname())
            .usersShouldBeContainsExactInTable(friend);
    }

    @TUser(friends = @TUsers(quantity = 3))
    @Test
    @DisplayName("[WEB] Проверка получения друзей пользователя с фильтрацией по lastname")
    void shouldFriendsWithLastnameFilterTest(TestUser user) {
        TestUser friend = user.getFriends().getFirst();
        PeoplePage.open()
            .openFriendsTab()
            .search(friend.getLastname())
            .usersShouldBeContainsExactInTable(friend);
    }

    @TUser(
        friends = @TUsers(quantity = 1),
        incomeInvite = @TUsers(quantity = 1),
        outcomeInvite = @TUsers(quantity = 1),
        allPeople = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[WEB] Проверка отсутствия неподтвержденных друзей в списке друзей пользователя")
    void shouldFriendsPendingListTest(TestUser user) {
        TestUser friend = user.getFriends().getFirst();
        PeoplePage.open()
            .openFriendsTab()
            .search(friend.getLastname())
            .usersShouldBeContainsExactInTable(friend);
    }

    @TUser
    @Test
    @DisplayName("[WEB] Проверка пустого списка друзей")
    void shouldEmptyFriendsListTest() {
        PeoplePage.open()
            .openFriendsTab()
            .noUserYetMessageShouldBePresented();
    }

    @TUser(
        friends = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[WEB] Проверка удаления из друзей")
    void shouldDeleteFriendshipTest(TestUser user) {
        PeoplePage.open()
            .openFriendsTab()
            .deleteFriend(user.getFriends().getFirst().getUsername())
            .shouldAddFriendButton();
    }
}

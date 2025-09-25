package guru.qa.rangiffler.tests.e2e.test.web.people;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.WebTest;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.web.page.PeoplePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@ApiLogin
@FeaturePeople
@WebTest
@DisplayName("[WEB] Список людей")
class AllPeopleTabTest {

    @TUser(allPeople = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения всех пользователей с фильтрацией по username")
    void shouldFriendsWithUsernameFilterTest(TestUser user) {
        TestUser friend = user.getAllPeople().getFirst();
        PeoplePage.open()
            .openAllPeopleTab()
            .search(friend.getUsername())
            .usersShouldBeContainsExactInTable(friend);
    }

    @TUser(allPeople = @TUsers(quantity = 3))
    @Test
    @DisplayName("[WEB] Проверка получения всех пользователей с фильтрацией по firstname")
    void shouldFriendsWithFirstnameFilterTest(TestUser user) {
        TestUser friend = user.getAllPeople().getFirst();
        PeoplePage.open()
            .openAllPeopleTab()
            .search(friend.getFirstname())
            .usersShouldBeContainsExactInTable(friend);
    }

    @TUser(allPeople = @TUsers(quantity = 3))
    @Test
    @DisplayName("[WEB] Проверка получения всех пользователей с фильтрацией по lastname")
    void shouldFriendsWithLastnameFilterTest(TestUser user) {
        TestUser friend = user.getAllPeople().getFirst();
        PeoplePage.open()
            .openAllPeopleTab()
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
    @DisplayName("[WEB] Проверка присутствия всех пользователей в списке")
    void shouldFriendsPendingListTest(TestUser user) {
        TestUser friend = user.getAllPeople().getFirst();
        TestUser incomingFriendRequestUser = user.getIncomeInvitations().getFirst();
        TestUser outgoingFriendRequestUser = user.getAllPeople().getFirst();
        TestUser allPeopleUser = user.getAllPeople().getFirst();

        PeoplePage.open()
            .openAllPeopleTab()
            .search(friend.getUsername())
            .usersShouldBeContainsInTable(friend)
            .search(incomingFriendRequestUser.getUsername())
            .usersShouldBeContainsInTable(incomingFriendRequestUser)
            .search(outgoingFriendRequestUser.getUsername())
            .usersShouldBeContainsInTable(outgoingFriendRequestUser)
            .search(allPeopleUser.getUsername())
            .usersShouldBeContainsInTable(allPeopleUser);
    }

    @TUser
    @Test
    @DisplayName("[WEB] Проверка пустого списка всех пользователей")
    void shouldEmptyFriendsListTest() {
        PeoplePage.open()
            .openAllPeopleTab()
            .noUserYetMessageShouldBePresented();
    }

    @TUser(allPeople = @TUsers(quantity = 1))
    @Test
    @DisplayName("[WEB] Проверка отправки заявки в друзья")
    void shouldSentFriendshipTest(TestUser user) {
        TestUser allPeopleUser = user.getAllPeople().getFirst();
        PeoplePage.open()
            .openAllPeopleTab()
            .search(allPeopleUser.getUsername())
            .addFriend(allPeopleUser.getUsername())
            .shouldWaitingStatus();
    }
}

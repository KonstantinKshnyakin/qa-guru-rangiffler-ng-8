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
@DisplayName("[WEB] Входящие заявки в друзья")
class IncomeInvitationsTabTest {

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения всех входящих заявок в друзья")
    void shouldIncomeInvitationsTest(TestUser user) {
        PeoplePage.open()
            .openIncomeInvitationsTab()
            .usersShouldBeContainsExactInTable(user.getIncomeInvitations());
    }

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения входящих заявок в друзья пользователя с фильтрацией по username")
    void shouldIncomeInvitationsWithUsernameFilterTest(TestUser user) {
        TestUser incomingFriendRequestUser = user.getIncomeInvitations().getFirst();
        PeoplePage.open()
            .openIncomeInvitationsTab()
            .search(incomingFriendRequestUser.getUsername())
            .usersShouldBeContainsExactInTable(incomingFriendRequestUser);
    }

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения входящих заявок в друзья пользователя с фильтрацией по firstname")
    void shouldIncomeInvitationsWithFirstnameFilterTest(TestUser user) {
        TestUser incomingFriendRequestUser = user.getIncomeInvitations().getFirst();
        PeoplePage.open()
            .openIncomeInvitationsTab()
            .search(incomingFriendRequestUser.getFirstname())
            .usersShouldBeContainsExactInTable(incomingFriendRequestUser);
    }

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения входящих заявок в друзья пользователя с фильтрацией по lastname")
    void shouldIncomeInvitationsWithLastnameFilterTest(TestUser user) {
        TestUser incomingFriendRequestUser = user.getIncomeInvitations().getFirst();
        PeoplePage.open()
            .openIncomeInvitationsTab()
            .search(incomingFriendRequestUser.getLastname())
            .usersShouldBeContainsExactInTable(incomingFriendRequestUser);
    }

    @TUser(
        friends = @TUsers(quantity = 1),
        incomeInvite = @TUsers(quantity = 1),
        outcomeInvite = @TUsers(quantity = 1),
        allPeople = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[WEB] Проверка отсутствия друзей и исходящих заявок в списке входящих заявок в друзья")
    void shouldOutcomeInvitationAndFriendsFriendsTest(TestUser user) {
        TestUser incomingFriendRequestUser = user.getIncomeInvitations().getFirst();
        PeoplePage.open()
            .openIncomeInvitationsTab()
            .search(incomingFriendRequestUser.getLastname())
            .usersShouldBeContainsExactInTable(incomingFriendRequestUser);
    }

    @TUser
    @Test
    @DisplayName("[WEB] Проверка пустого списка входящих заявок в друзья")
    void shouldEmptyFriendsListTest() {
        PeoplePage.open()
            .openIncomeInvitationsTab()
            .noUserYetMessageShouldBePresented();
    }

    @TUser(
        incomeInvite = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[WEB] Проверка принятия заявки в друзья")
    void shouldAcceptFriendshipTest(TestUser user) {
        PeoplePage.open()
            .openIncomeInvitationsTab()
            .acceptInvitation(user.getIncomeInvitations().getFirst().getUsername())
            .shouldRemoveFriendButton();

    }

    @TUser(
        incomeInvite = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[WEB] Проверка отклонения заявки в друзья")
    void shouldRejectFriendshipTest(TestUser user) {
        PeoplePage.open()
            .openIncomeInvitationsTab()
            .rejectInvitation(user.getIncomeInvitations().getFirst().getUsername())
            .shouldAddFriendButton();

    }
}

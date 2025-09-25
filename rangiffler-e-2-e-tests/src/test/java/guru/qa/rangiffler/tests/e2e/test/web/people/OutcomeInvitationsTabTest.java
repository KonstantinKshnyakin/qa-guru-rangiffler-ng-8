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
@DisplayName("[WEB] Исходящие заявки в друзья")
class OutcomeInvitationsTabTest {

    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения всех исходящих заявок в друзья")
    void shouldOutcomeInvitationsListTest(TestUser user) {
        PeoplePage.open()
            .openOutcomeInvitationsTab()
            .usersShouldBeContainsExactInTable(user.getOutcomeInvitations());
    }

    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения исходящих заявок в друзья пользователя с фильтрацией по username")
    void shouldOutcomeInvitationsWithUsernameFilterTest(TestUser user) {
        TestUser outgoingFriendRequestUser = user.getOutcomeInvitations().getFirst();
        PeoplePage.open()
            .openOutcomeInvitationsTab()
            .search(outgoingFriendRequestUser.getUsername())
            .usersShouldBeContainsExactInTable(outgoingFriendRequestUser);
    }

    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения исходящих заявок в друзья пользователя с фильтрацией по firstname")
    void shouldOutcomeInvitationsWithFirstnameFilterTest(TestUser user) {
        TestUser outgoingFriendRequestUser = user.getOutcomeInvitations().getFirst();
        PeoplePage.open()
            .openOutcomeInvitationsTab()
            .search(outgoingFriendRequestUser.getFirstname())
            .usersShouldBeContainsExactInTable(outgoingFriendRequestUser);
    }

    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[WEB] Проверка получения исходящих заявок в друзья пользователя с фильтрацией по lastname")
    void shouldOutcomeInvitationsWithLastnameFilterTest(TestUser user) {
        TestUser outgoingFriendRequestUser = user.getOutcomeInvitations().getFirst();
        PeoplePage.open()
            .openOutcomeInvitationsTab()
            .search(outgoingFriendRequestUser.getLastname())
            .usersShouldBeContainsExactInTable(outgoingFriendRequestUser);
    }

    @TUser(
        friends = @TUsers(quantity = 1),
        incomeInvite = @TUsers(quantity = 1),
        outcomeInvite = @TUsers(quantity = 1),
        allPeople = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[WEB] Проверка отсутствия друзей и исходящих заявок в списке исходящих заявок в друзья")
    void shouldOutcomeInvitationFriendsListTest(TestUser user) {
        TestUser outgoingFriendRequestUser = user.getOutcomeInvitations().getFirst();
        PeoplePage.open()
            .openOutcomeInvitationsTab()
            .search(outgoingFriendRequestUser.getLastname())
            .usersShouldBeContainsExactInTable(outgoingFriendRequestUser);
    }

    @TUser
    @Test
    @DisplayName("[WEB] Проверка пустого списка исходящих заявок в друзья")
    void shouldEmptyFriendsListTest() {
        PeoplePage.open()
            .openOutcomeInvitationsTab()
            .noUserYetMessageShouldBePresented();
    }
}

package guru.qa.rangiffler.tests.e2e.test.grpc.userdata;


import guru.qa.rangiffler.grpc.userdata.UsersRequest;
import guru.qa.rangiffler.grpc.userdata.UsersRequestType;
import guru.qa.rangiffler.grpc.userdata.UsersResponse;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagUserdataService;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

@TagUserdataService
@FeaturePeople
@DisplayName("[GRPC] Userdata.getUsers(OUTCOME_INVITE)")
class GetUserFriendsOutcomeRequestsTest extends UserdataTestBase {

    @Test
    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @DisplayName("[GRPC] Проверка получения всех исходящих запросов в друзья")
    void shouldReturnAllUserTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getOutcomeInvitations(), null, false, response);
    }

    @Test
    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @DisplayName("[GRPC] Проверка получения всех исходящих запросов в друзья по username")
    void shouldReturnFilteredByUsernameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getOutcomeInvitations().getFirst().getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getOutcomeInvitations().getFirst(), user.getOutcomeInvitations().get(1), false, response);
    }

    @Test
    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @DisplayName("[GRPC] Проверка получения всех исходящих запросов в друзья по first name")
    void shouldReturnFilteredByFirstnameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getOutcomeInvitations().getFirst().getFirstname())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getOutcomeInvitations().getFirst(), user.getOutcomeInvitations().get(1), false, response);
    }

    @Test
    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @DisplayName("[GRPC] Проверка получения всех исходящих запросов в друзья по last name")
    void shouldReturnFilteredByLastnameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getOutcomeInvitations().getFirst().getLastname())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getOutcomeInvitations().getFirst(), user.getOutcomeInvitations().get(1), false, response);
    }

    @Test
    @TUser(
        friends = @TUsers(quantity = 1),
        incomeInvite = @TUsers(quantity = 1),
        outcomeInvite = @TUsers(quantity = 1),
        allPeople = @TUsers(quantity = 1)
    )
    @DisplayName("[GRPC] Проверка исключения друзей и входящие запросы из списка исходящих запросов")
    void shouldExcludeNotMatchPeopleFromListTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        ArrayList<TestUser> userNotContains = new ArrayList<>();
        userNotContains.addAll(user.getIncomeInvitations());
        userNotContains.addAll(user.getFriends());
        userNotContains.addAll(user.getAllPeople());
        assertUsersResponse(List.of(user.getOutcomeInvitations().getFirst()), userNotContains, false, response);
    }

    @Test
    @TUser
    @DisplayName("[GRPC] Проверка отсутствия исходящих запросов на дружбу")
    void shouldNoOutgoingFriendTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(10)
            .build();
        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);
        assertUsersResponseIsEmpty(response);
    }

    @Test
    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @DisplayName("[GRPC] Проверка отсутствия исходящих запросов на дружбу при поиске по невалидному username")
    void shouldInvalidUsernameFilterTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery("invalidUsername")
            .setPage(0)
            .setSize(10)
            .build();
        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponseIsEmpty(response);
    }

    @Test
    @TUser(outcomeInvite = @TUsers(quantity = 2))
    @DisplayName("[GRPC] Проверка ошибки при Page -1")
    void shouldInvalidPageNumberTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(-1)
            .setSize(10)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUsers(request));
    }
}

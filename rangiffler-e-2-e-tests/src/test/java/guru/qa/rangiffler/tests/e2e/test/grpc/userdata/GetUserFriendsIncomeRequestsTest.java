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
@DisplayName("[GRPC] Userdata.getUsers(INCOME_INVITE)")
class GetUserFriendsIncomeRequestsTest extends UserdataTestBase {

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения входящих заявок на дружбу")
    void shouldReturnAllUserTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.INCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getIncomeInvitations(), null, false, response);
    }

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения входящих заявок на дружбу с фильтром по username")
    void shouldReturnFilteredByUsernameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.INCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getIncomeInvitations().getFirst().getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getIncomeInvitations().getFirst(), user.getIncomeInvitations().get(1), false, response);
    }

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения входящих заявок на дружбу с фильтром по firstName")
    void shouldReturnFilteredByFirstnameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.INCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getIncomeInvitations().getFirst().getFirstname())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getIncomeInvitations().getFirst(), user.getIncomeInvitations().get(1), false, response);
    }

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения входящих заявок на дружбу с фильтром по lastName")
    void shouldReturnFilteredByLastnameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.INCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getIncomeInvitations().getFirst().getLastname())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getIncomeInvitations().getFirst(), user.getIncomeInvitations().get(1), false, response);
    }

    @TUser(
        friends = @TUsers(quantity = 1),
        incomeInvite = @TUsers(quantity = 1),
        outcomeInvite = @TUsers(quantity = 1),
        allPeople = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[GRPC] Проверка отсутствия друзей и исходящих заявок в списке входящих")
    void shouldExcludeNotMatchPeopleFromListTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.INCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        ArrayList<TestUser> userNotContains = new ArrayList<>();
        userNotContains.addAll(user.getOutcomeInvitations());
        userNotContains.addAll(user.getFriends());
        userNotContains.addAll(user.getAllPeople());
        assertUsersResponse(List.of(user.getIncomeInvitations().getFirst()), userNotContains, false, response);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка получения входящих заявок на дружбу")
    void shouldNoFriendshipRequestsTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.INCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponseIsEmpty(response);
    }

    @TUser(incomeInvite = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения входящих заявок по несуществующему пользователю")
    void shouldFilterUsersByNoneExistUsernameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.INCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery("nonexistentuser")
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponseIsEmpty(response);
    }

    @Test
    @DisplayName("[GRPC] Проверка получения входящих заявок по пустому username")
    void shouldInvalidUsernameTest() {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.INCOME_INVITE)
            .setUsername("")
            .setPage(0)
            .setSize(10)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUsers(request));
    }
}

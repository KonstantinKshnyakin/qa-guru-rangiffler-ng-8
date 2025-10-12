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
@DisplayName("[GRPC] Userdata.getUsers(FRIENDS)")
class GetUserFriendsTest extends UserdataTestBase {

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения всех друзей")
    void shouldReturnAllUserTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.FRIENDS)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getFriends(), null, false, response);
    }

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения друзей с фильтром по username")
    void shouldReturnFilteredByUsernameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.FRIENDS)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getFriends().get(0).getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getFriends().getFirst(), user.getFriends().get(1), false, response);
    }

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения друзей с фильтром по first name")
    void shouldReturnFilteredByFirstnameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.FRIENDS)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getFriends().get(0).getFirstname())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getFriends().getFirst(), user.getFriends().get(1), false, response);
    }

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения друзей с фильтром по last name")
    void shouldReturnFilteredByLastnameTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.FRIENDS)
            .setUsername(user.getUsername())
            .setSearchQuery(user.getFriends().getFirst().getLastname())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        assertUsersResponse(user.getFriends().getFirst(), user.getFriends().get(1), false, response);
    }

    @TUser(
        friends = @TUsers(quantity = 1),
        incomeInvite = @TUsers(quantity = 1),
        outcomeInvite = @TUsers(quantity = 1),
        allPeople = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[GRPC] Проверка отсутствия в списке друзей с неподтвержденным статусом дружбы")
    void shouldExcludeNotMatchPeopleFromListTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.FRIENDS)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);

        ArrayList<TestUser> userNotContains = new ArrayList<>();
        userNotContains.addAll(user.getIncomeInvitations());
        userNotContains.addAll(user.getOutcomeInvitations());
        userNotContains.addAll(user.getAllPeople());
        assertUsersResponse(List.of(user.getFriends().getFirst()), userNotContains, false, response);
    }

    @Test
    @DisplayName("[GRPC] Проверка валидации пустого имени пользователя")
    void shouldReturnErrorForEmptyUsernameTest() {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername("")
            .setPage(0)
            .setSize(10)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUsers(request));
    }

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка валидации некорректного фильтра по имени")
    void shouldReturnErrorForInvalidFirstnameFilterTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setSearchQuery("InvalidFirstname")
            .setPage(0)
            .setSize(10)
            .build();

        UsersResponse response = USERDATA_SERVICE_STUB.getUsers(request);
        assertUsersResponseIsEmpty(response);
    }

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка валидации некорректного размера страницы")
    void shouldReturnErrorForInvalidPageSizeTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(-1)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUsers(request));
    }

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка валидации страницы с нулевым значением")
    void shouldReturnErrorForZeroPageSizeTest(TestUser user) {
        UsersRequest request = UsersRequest.newBuilder()
            .setType(UsersRequestType.OUTCOME_INVITE)
            .setUsername(user.getUsername())
            .setPage(0)
            .setSize(0)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUsers(request));
    }
}

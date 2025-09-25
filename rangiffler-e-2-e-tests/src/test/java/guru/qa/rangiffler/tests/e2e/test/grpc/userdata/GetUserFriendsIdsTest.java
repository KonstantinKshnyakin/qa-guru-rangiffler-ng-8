package guru.qa.rangiffler.tests.e2e.test.grpc.userdata;


import guru.qa.rangiffler.grpc.userdata.FriendIdsResponse;
import guru.qa.rangiffler.grpc.userdata.UsernameRequest;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagUserdataService;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@TagUserdataService
@FeaturePeople
@DisplayName("[GRPC] Userdata.getFriendsIds")
class GetUserFriendsIdsTest extends UserdataTestBase {

    @TUser(friends = @TUsers(quantity = 2))
    @Test
    @DisplayName("[GRPC] Проверка получения списка всех друзей")
    void shouldReturnAllUserFriendIdsTest(TestUser user) {
        UsernameRequest request = UsernameRequest.newBuilder()
            .setUsername(user.getUsername())
            .build();
        FriendIdsResponse response = USERDATA_SERVICE_STUB.getFriendsIds(request);
        assertFriendIdsResponse(user.getFriends(), response);
    }

    @TUser(
        friends = @TUsers(quantity = 1),
        incomeInvite = @TUsers(quantity = 1),
        outcomeInvite = @TUsers(quantity = 1),
        allPeople = @TUsers(quantity = 1)
    )
    @Test
    @DisplayName("[GRPC] Проверка отсутствия неподтвержденных друзей в списке")
    void shouldExcludePendingFriendsIdsTest(TestUser user) {
        UsernameRequest request = UsernameRequest.newBuilder()
            .setUsername(user.getUsername())
            .build();
        FriendIdsResponse response = USERDATA_SERVICE_STUB.getFriendsIds(request);
        assertFriendIdsResponse(user.getFriends(), response);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка получения пустого списка друзей пользователя")
    void shouldReturnEmptyListForUserWithoutFriendsTest(TestUser user) {
        UsernameRequest request = UsernameRequest.newBuilder()
            .setUsername(user.getUsername())
            .build();
        FriendIdsResponse response = USERDATA_SERVICE_STUB.getFriendsIds(request);

        Assertions.assertNotNull(response, "Ответ не должен быть null");
        Assertions.assertEquals(0, response.getFriendIdsCount(),
            "Список id друзей должен быть пустым");
    }
}

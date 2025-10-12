package guru.qa.rangiffler.tests.e2e.test.grpc.userdata;


import guru.qa.rangiffler.grpc.userdata.User;
import guru.qa.rangiffler.grpc.userdata.UserByIdRequest;
import guru.qa.rangiffler.grpc.userdata.UsernameRequest;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagUserdataService;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

@TagUserdataService
@FeaturePeople
@DisplayName("[GRPC] Userdata.getUserByUsername/getUserById")
class GetUserTest extends UserdataTestBase {

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка получения пользователя по username")
    void shouldGetUserByUsernameTest(TestUser user) {
        UsernameRequest request = UsernameRequest.newBuilder()
            .setUsername(user.getUsername())
            .build();
        User response = USERDATA_SERVICE_STUB.getUserByUsername(request);
        assertUser(user, response);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка получения пользователя по id")
    void shouldGetUserByIdTest(TestUser user) {
        UserByIdRequest request = UserByIdRequest.newBuilder()
            .setId(user.getId().toString())
            .build();
        User response = USERDATA_SERVICE_STUB.getUserById(request);
        assertUser(user, response);
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с пустым username")
    void shouldReturnErrorForEmptyUsernameTest() {
        UsernameRequest request = UsernameRequest.newBuilder().setUsername("").build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserByUsername(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с несуществующим username")
    void shouldReturnErrorForUnknownUsernameTest() {
        UsernameRequest request = UsernameRequest.newBuilder().setUsername("unknownUser").build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserByUsername(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с пустым ID")
    void shouldReturnErrorForEmptyUserIdTest() {
        UserByIdRequest request = UserByIdRequest.newBuilder().setId("").build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserById(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с null username")
    void shouldReturnErrorForNullUsernameTest() {
        UsernameRequest request = UsernameRequest.newBuilder().build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserByUsername(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с несуществующим id")
    void shouldReturnErrorForNonExistentUserIdTest() {
        UserByIdRequest request = UserByIdRequest.newBuilder().setId(UUID.randomUUID().toString()).build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserById(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с id, состоящим из пробелов")
    void shouldReturnErrorForWhitespaceUserIdTest() {
        UserByIdRequest request = UserByIdRequest.newBuilder().setId("   ").build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserById(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с очень длинным username")
    void shouldReturnErrorForOverlyLongUsernameTest() {
        UsernameRequest request = UsernameRequest.newBuilder()
            .setUsername("a".repeat(300))
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserByUsername(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с некорректным id")
    void shouldReturnErrorForInvalidUserIdTest() {
        UserByIdRequest request = UserByIdRequest.newBuilder().setId("invalid_uuid").build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserById(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка запроса пользователя с id, содержащим спецсимволы")
    void shouldReturnErrorForUserIdWithSpecialCharactersTest() {
        UserByIdRequest request = UserByIdRequest.newBuilder().setId("!@#$%^&*()").build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.getUserById(request));
    }
}

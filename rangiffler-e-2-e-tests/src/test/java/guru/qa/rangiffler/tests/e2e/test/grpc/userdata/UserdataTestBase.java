package guru.qa.rangiffler.tests.e2e.test.grpc.userdata;


import com.google.inject.Inject;
import guru.qa.rangiffler.grpc.userdata.*;
import guru.qa.rangiffler.grpc.userdata.UserdataServiceGrpc.UserdataServiceBlockingStub;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.UserdataUserEntity;
import guru.qa.rangiffler.tests.e2e.db.repository.UserRepository;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.GrpcTest;
import guru.qa.rangiffler.tests.e2e.mapper.UserMapper;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.utils.AwaitUtil;
import guru.qa.rangiffler.tests.e2e.utils.GrpcLogInterceptor;
import io.grpc.Channel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import io.qameta.allure.grpc.AllureGrpc;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;
import static org.junit.jupiter.api.Assertions.*;

@GrpcTest
public abstract class UserdataTestBase {

    private static final Channel channel = ManagedChannelBuilder
        .forAddress(CFG.userdataHost(), CFG.userdataPort())
        .intercept(new GrpcLogInterceptor())
        .intercept(new AllureGrpc())
        .usePlaintext()
        .build();

    protected static final UserdataServiceBlockingStub USERDATA_SERVICE_STUB = UserdataServiceGrpc.newBlockingStub(channel);

    @Inject
    protected UserRepository userRepository;

    private void assertUsersPresent(List<TestUser> expected, UsersResponse response) {
        if (!CollectionUtils.isEmpty(expected)) {
            for (TestUser user : expected) {
                Assertions.assertTrue(
                    response.getUsersList().contains(UserMapper.toMessage(user, user.getFriendStatus())),
                    "Ожидали пользователя " + user + " в ответе"
                );
            }
        } else {
            Assertions.assertTrue(response.getUsersList().isEmpty(), "Ожидали пустой список пользователей");
        }
    }

    private void assertUsersAbsent(List<TestUser> notExpected, UsersResponse response) {
        if (!CollectionUtils.isEmpty(notExpected)) {
            for (TestUser user : notExpected) {
                Assertions.assertFalse(
                    response.getUsersList().contains(UserMapper.toMessage(user, user.getFriendStatus())),
                    "Не ожидали пользователя " + user + " в ответе"
                );
            }
        }
    }

    protected void assertFriendIdsResponse(List<TestUser> userContains, FriendIdsResponse response) {
        List<String> expIds = userContains.stream().map(u -> u.getId().toString()).toList();
        Assertions.assertEquals(expIds.size(), response.getFriendIdsCount(),
            "В ответе должен быть только id подтверждённых друзей");
        Assertions.assertTrue(response.getFriendIdsList().containsAll(expIds),
            "Возвращённые id должны соответствовать id только подтверждённого друга");
    }

    protected void assertUsersResponse(TestUser userContains, TestUser userNotContains, boolean expHashNext, UsersResponse response) {
        Assertions.assertAll(
            () -> Assertions.assertEquals(1, response.getUsersCount(), "Некорректное количество друзей в ответе"),
            () -> Assertions.assertEquals(expHashNext, response.getHasNext(), "Не должно быть следующей страницы"),
            () -> assertUsersPresent(List.of(userContains), response),
            () -> assertUsersAbsent(List.of(userNotContains), response)
        );
    }

    protected void assertUsersResponse(List<TestUser> userContains, List<TestUser> userNotContains, boolean expHashNext, UsersResponse response) {
        Assertions.assertAll(
            () -> Assertions.assertEquals(userContains.size(), response.getUsersCount(), "Некорректное количество друзей в ответе"),
            () -> Assertions.assertEquals(expHashNext, response.getHasNext(), "Не должно быть следующей страницы"),
            () -> assertUsersPresent(userContains, response),
            () -> assertUsersAbsent(userNotContains, response)
        );
    }

    protected void assertUsersResponseIsEmpty(UsersResponse response) {
        assertUsersResponse(List.of(), List.of(), false, response);
    }

    protected void assertUser(User expGrpcUser, User actGrpcUser) {
        assertAll("Валидация ответа обновления",
            () -> assertEquals(expGrpcUser.getUsername(), actGrpcUser.getUsername(), "Неверное имя пользователя"),
            () -> assertEquals(expGrpcUser.getFirstname(), actGrpcUser.getFirstname(), "Неверное имя"),
            () -> assertEquals(expGrpcUser.getLastname(), actGrpcUser.getLastname(), "Неверная фамилия"),
            () -> assertEquals(expGrpcUser.getAvatar(), actGrpcUser.getAvatar(), "Аватар не совпадает"),
            () -> assertEquals(expGrpcUser.getCountryCode(), actGrpcUser.getCountryCode(), "Неверный идентификатор страны")
        );
    }

    protected void assertUser(TestUser testUser, User grpcUser) {
        assertAll("Валидация ответа обновления",
            () -> assertEquals(testUser.getId().toString(), grpcUser.getId(), "ID пользователя не должен изменяться"),
            () -> assertEquals(testUser.getUsername(), grpcUser.getUsername(), "Неверное имя пользователя"),
            () -> assertEquals(testUser.getFirstname(), grpcUser.getFirstname(), "Неверное имя"),
            () -> assertEquals(testUser.getLastname(), grpcUser.getLastname(), "Неверная фамилия"),
            () -> assertArrayEquals(testUser.getAvatar(), grpcUser.getAvatar().toByteArray(), "Аватар не совпадает"),
            () -> assertEquals(testUser.getCountry().getCode(), grpcUser.getCountryCode(), "Неверный идентификатор страны")
        );
    }

    protected void assertUser(UserdataUserEntity userdataUserEntity, User grpcUser) {
        assertAll("Проверка данных в БД",
            () -> assertEquals(userdataUserEntity.getId().toString(), grpcUser.getId(), "Несовпадение ID"),
            () -> assertEquals(userdataUserEntity.getUsername(), grpcUser.getUsername(), "Несовпадение имени пользователя"),
            () -> assertEquals(userdataUserEntity.getFirstname(), grpcUser.getFirstname(), "Несовпадение имени"),
            () -> assertEquals(userdataUserEntity.getLastname(), grpcUser.getLastname(), "Несовпадение фамилии"),
            () -> assertArrayEquals(userdataUserEntity.getAvatar(), grpcUser.getAvatar().toByteArray(), "Несовпадение аватара"),
            () -> assertEquals(userdataUserEntity.getCountryCode(), grpcUser.getCountryCode(), "Несовпадение идентификатора страны")
        );
    }

    protected void assertUser(TestUser testUser, User grpcUser, FriendStatus friendStatus) {
        assertAll("Валидация ответа обновления",
            () -> assertEquals(testUser.getId().toString(), grpcUser.getId(), "ID пользователя не должен изменяться"),
            () -> assertEquals(testUser.getUsername(), grpcUser.getUsername(), "Неверное имя пользователя"),
            () -> assertEquals(testUser.getFirstname(), grpcUser.getFirstname(), "Неверное имя"),
            () -> assertEquals(testUser.getLastname(), grpcUser.getLastname(), "Неверная фамилия"),
            () -> assertArrayEquals(testUser.getAvatar(), grpcUser.getAvatar().toByteArray(), "Аватар не совпадает"),
            () -> assertEquals(testUser.getCountry().getCode(), grpcUser.getCountryCode(), "Неверный идентификатор страны"),
            () -> assertEquals(friendStatus, grpcUser.getFriendStatus())
        );
    }

    protected StatusRuntimeException assertGrpcException(Executable executable, String... messageContains) {
        StatusRuntimeException exception = assertThrows(StatusRuntimeException.class, executable,
            "Ожидается ошибка GRPC вызова");
        for (String message : messageContains) {
            assertTrue(exception.getMessage().contains(message),
                "Сообщение исключения не содержит '%s'".formatted(message));
        }
        return exception;
    }

    protected void assertFriendshipState(
        String requesterId,
        String addresseeId,
        Predicate<Optional<FriendshipEntity>> predicate
    ) {
        AwaitUtil.awaitAndAssert(
            () -> {
                Optional<FriendshipEntity> friendship = userRepository.findFriendshipByRequesterIdAndAddresseeId(requesterId, addresseeId);
                return predicate.test(friendship);
            }
        );
    }

    protected void assertFriendshipState(
        String requesterId,
        String addresseeId,
        FriendshipStatus friendshipStatus
    ) {
        assertFriendshipState(requesterId, addresseeId,
            optFriendship -> optFriendship.map(fs -> fs.getStatus().equals(friendshipStatus)).orElse(false)
        );
    }

    protected void assertFriendshipNotPresent(
        String requesterId,
        String addresseeId
    ) {
        assertFriendshipState(requesterId, addresseeId, Optional::isEmpty);
    }
}

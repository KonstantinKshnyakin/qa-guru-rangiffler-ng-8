package guru.qa.rangiffler.tests.e2e.test.grpc.userdata;

import com.google.protobuf.ByteString;
import guru.qa.rangiffler.grpc.userdata.User;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.UserdataUserEntity;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagUserdataService;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.utils.Generator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

@TagUserdataService
@FeaturePeople
@DisplayName("[GRPC] Userdata.updateUser")
class UpdateUserTest extends UserdataTestBase {

    @TUser(country = Countries.DE)
    @Test
    @DisplayName("[GRPC] Проверка успешного обновления данных пользователя")
    void shouldUpdateUserDetailsTest(TestUser existingUser) {
        User updateRequest = User.newBuilder()
            .setUsername(existingUser.getUsername())
            .setFirstname(Generator.genFirstname())
            .setLastname(Generator.genLastname())
            .setAvatar(ByteString.copyFrom(new byte[]{}))
            .setCountryCode(Countries.CN.getCode())
            .build();

        User updatedResponse = USERDATA_SERVICE_STUB.updateUser(updateRequest);
        assertUser(updateRequest, updatedResponse);

        UserdataUserEntity userFromDb = userRepository.findRequiredByUsername(existingUser.getUsername());
        assertUser(userFromDb, updatedResponse);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка невозможности изменения идентификатора пользователя")
    void shouldNotAllowChangingUserIdTest(TestUser existingUser) {
        User updateRequest = User.newBuilder()
            .setId(UUID.randomUUID().toString())
            .setUsername(existingUser.getUsername())
            .setFirstname(existingUser.getFirstname())
            .setCountryCode(existingUser.getCountry().getCode())
            .setLastname(existingUser.getLastname())
            .setAvatar(ByteString.copyFrom(existingUser.getAvatar()))
            .build();

        User grpcUser = USERDATA_SERVICE_STUB.updateUser(updateRequest);
        assertUser(existingUser, grpcUser);

        UserdataUserEntity userFromDb = userRepository.findRequiredByUsername(existingUser.getUsername());
        assertUser(userFromDb, grpcUser);
    }

    @Test
    @DisplayName("[GRPC] Проверка невозможности обновления несуществующего пользователя")
    void shouldFailUpdatingNonExistingUserTest() {
        String randomUsername = Generator.genUsername();
        User updateRequest = User.newBuilder()
            .setUsername(randomUsername)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.updateUser(updateRequest), randomUsername);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка обновления пользователя с пустым именем пользователя")
    void shouldFailUpdatingWithEmptyUsername(TestUser existingUser) {
        User updateRequest = User.newBuilder()
            .setUsername("")
            .setFirstname(existingUser.getFirstname())
            .setLastname(existingUser.getLastname())
            .setCountryCode(existingUser.getCountry().getCode())
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.updateUser(updateRequest));
    }
}

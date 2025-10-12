package guru.qa.rangiffler.tests.e2e.test.grpc.photo;


import com.google.protobuf.ByteString;
import guru.qa.rangiffler.grpc.photo.CreatePhotoRequest;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.PhotoEntity;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagPhotoService;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.utils.AwaitUtil;
import guru.qa.rangiffler.tests.e2e.utils.Generator;
import io.grpc.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static guru.qa.rangiffler.tests.e2e.testdata.Countries.RU;
import static org.junit.jupiter.api.Assertions.assertEquals;

@TagPhotoService
@FeatureTravel
@DisplayName("[GRPC] Photo.createPhoto")
class CreatePhotoTest extends PhotoTestBase {

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка добавления фотокарточки")
    void shouldCreatePhotoTest(TestUser user) {
        String description = UUID.randomUUID().toString();
        String countryCode = RU.getCode();
        String userId = user.getIdToStr();

        CreatePhotoRequest request = CreatePhotoRequest.newBuilder()
            .setUserId(userId)
            .setSrc(ByteString.EMPTY)
            .setCountryCode(countryCode)
            .setDescription(description)
            .build();

        PHOTO_SERVICE_STUB.createPhoto(request);

        PhotoEntity photo = AwaitUtil.until(
            () -> photoRepository.findByUserId(user.getId()),
            photoEntities -> !photoEntities.isEmpty()
        ).getFirst();

        assertEquals(userId, photo.getUserId().toString(), "ID пользователя не совпадает");
        assertEquals(countryCode, photo.getCountryCode(), "ID страны не совпадает");
        assertEquals(description, photo.getDescription(), "Описание не совпадает");

    }

    @Test
    @DisplayName("[GRPC] Проверка создания фотокарточки с пустым userId")
    void shouldCreatePhotoWithEmptyIdTest() {
        String description = Generator.genFirstname();
        CreatePhotoRequest request = CreatePhotoRequest.newBuilder()
            .setUserId("")
            .setSrc(ByteString.EMPTY)
            .setCountryCode(RU.getCode())
            .setDescription(description)
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.createPhoto(request), Status.Code.ABORTED);
    }

    @Test
    @DisplayName("[GRPC] Проверка создания фотокарточки с пробелом в userId")
    void shouldCreatePhotoWithSpaceIdTest() {
        String description = Generator.genFirstname();
        CreatePhotoRequest request = CreatePhotoRequest.newBuilder()
            .setUserId(" ")
            .setSrc(ByteString.EMPTY)
            .setCountryCode(RU.getCode())
            .setDescription(description)
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.createPhoto(request), Status.Code.ABORTED);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка создания фотокарточки с пустым CountryId")
    void shouldCreatePhotoWithEmptyCountryIdTest(TestUser user) {
        String description = Generator.genFirstname();
        CreatePhotoRequest request = CreatePhotoRequest.newBuilder()
            .setUserId(user.getId().toString())
            .setSrc(ByteString.EMPTY)
            .setCountryCode("")
            .setDescription(description)
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.createPhoto(request), Status.Code.ABORTED);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка создания фотокарточки с пробелом в CountryId")
    void shouldCreatePhotoWithSpaceCountryIdTest(TestUser user) {
        String description = Generator.genFirstname();
        CreatePhotoRequest request = CreatePhotoRequest.newBuilder()
            .setUserId(user.getId().toString())
            .setSrc(ByteString.EMPTY)
            .setCountryCode(" ")
            .setDescription(description)
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.createPhoto(request), Status.Code.ABORTED);
    }
}

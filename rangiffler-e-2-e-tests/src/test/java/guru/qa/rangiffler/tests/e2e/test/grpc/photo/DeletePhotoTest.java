package guru.qa.rangiffler.tests.e2e.test.grpc.photo;

import com.google.protobuf.BoolValue;
import guru.qa.rangiffler.grpc.photo.DeletePhotoRequest;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TPhoto;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsDetails;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagPhotoService;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.Images;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import io.grpc.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@TagPhotoService
@FeatureTravel
@DisplayName("[GRPC] Photo.deletePhoto")
class DeletePhotoTest extends PhotoTestBase {

    @TUser(
        photos = @TPhoto(countryCode = Countries.CA, image = Images.CALIFORNIA_PHOTO)
    )
    @Test
    @DisplayName("[GRPC] Проверка успешного удаления фотокарточки")
    void shouldDeletePhotoTest(TestUser user) {
        String photoId = user.getPhotos().getFirst().getIdToStr();
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
            .setUserId(user.getIdToStr())
            .setPhotoId(photoId)
            .build();

        BoolValue response = PHOTO_SERVICE_STUB.deletePhoto(request);

        assertTrue(response.getValue(), "Запрос на удаление фото должен вернуть true");
        assertPhotoIsNotPresent(photoId);
    }

    @Test
    @DisplayName("[GRPC] Проверка удаления фото с пустым userId")
    void shouldDeletePhotoWithEmptyUserIdTest() {
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
            .setUserId("")
            .setPhotoId("valid-photo-id")
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.deletePhoto(request), Status.Code.ABORTED);
    }


    @Test
    @DisplayName("[GRPC] Проверка удаления фото с пустым photoId")
    void shouldDeletePhotoWithEmptyPhotoIdTest() {
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
            .setUserId("valid-user-id")
            .setPhotoId("")
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.deletePhoto(request), Status.Code.ABORTED);
    }

    @Test
    @DisplayName("[GRPC] Проверка удаления фото с несуществующим userId")
    void shouldDeletePhotoWithNonExistentUserIdTest() {
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
            .setUserId("non-existent-user-id")
            .setPhotoId("valid-photo-id")
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.deletePhoto(request), Status.Code.ABORTED);
    }

    @Test
    @DisplayName("[GRPC] Проверка удаления фото без указания userId и photoId")
    void shouldDeletePhotoWithoutUserIdAndPhotoIdTest() {
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.deletePhoto(request), Status.Code.ABORTED);
    }

    @TUser(
        friends = @TUsers(
            quantity = 1,
            userDetails = @TUsDetails(
                photos = @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO)
            )
        )
    )
    @Test
    @DisplayName("[GRPC] Проверка удаления фотокарточки друга")
    void shouldUserFromDeletingFriendPhotoTest(TestUser user) {
        String photoId = user.getFriends().getFirst().getPhotos().getFirst().getIdToStr();
        DeletePhotoRequest deleteRequest = DeletePhotoRequest.newBuilder()
            .setUserId(user.getIdToStr())
            .setPhotoId(photoId)
            .build();


        assertGrpcException(() -> PHOTO_SERVICE_STUB.deletePhoto(deleteRequest),
            "PERMISSION_DENIED", photoId
        );
        assertPhotoIsPresent(photoId);
    }

    @TUser(
        photos = {
            @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO)
        }
    )
    @Test
    @DisplayName("[GRPC] Проверка удаления фото с некорректным userId")
    void shouldFailWhenUserIdIsInvalidTest(TestUser user) {
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
            .setUserId("invalid-user-id")  // Некорректный ID
            .setPhotoId(user.getPhotos().getFirst().getId().toString())
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.deletePhoto(request), Status.Code.ABORTED);
    }


    @TUser(
        photos = {
            @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO)
        }
    )
    @Test
    @DisplayName("[GRPC] Проверка удаления фото с некорректным photoId")
    void shouldFailWhenPhotoIdIsInvalidTest(TestUser user) {
        DeletePhotoRequest request = DeletePhotoRequest.newBuilder()
            .setUserId(user.getId().toString())
            .setPhotoId("invalid-photo-id")  // Некорректный ID фото
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.deletePhoto(request), Status.Code.ABORTED);
    }
}

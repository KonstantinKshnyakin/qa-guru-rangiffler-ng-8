package guru.qa.rangiffler.tests.e2e.test.grpc.photo;

import guru.qa.rangiffler.grpc.photo.UpdatePhotoRequest;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.PhotoEntity;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TPhoto;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsDetails;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagPhotoService;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.Images;
import guru.qa.rangiffler.tests.e2e.testdata.TestPhoto;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.utils.Generator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@TagPhotoService
@FeatureTravel
@DisplayName("[GRPC] Photo.updatePhoto")
class UpdateOtherUserPhotoTest extends PhotoTestBase {

    @TUser(
        friends = @TUsers(
            quantity = 1,
            userDetails = @TUsDetails(photos = @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO))
        )
    )
    @Test
    @DisplayName("[GRPC] Проверка изменения фотокарточки другого пользователя")
    void shouldFailWhenAttemptingToUpdateOtherUserPhoto(TestUser user) {
        TestPhoto friendPhoto = user.getFriends().getFirst().getPhotos().getFirst();
        String photoId = friendPhoto.getIdToStr();

        final UpdatePhotoRequest request = UpdatePhotoRequest.newBuilder()
            .setUserId(user.getIdToStr())
            .setId(photoId)
            .setCountryCode("ru")
            .setDescription(Generator.genUUID())
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.updatePhoto(request), "PERMISSION_DENIED", photoId);

        PhotoEntity existingPhoto = photoRepository.findRequiredPhotoById(friendPhoto.getId());
        assertPhoto(friendPhoto, existingPhoto);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка обновления несуществующей фотокарточки")
    void shouldUpdateNonExistentPhotoTest(TestUser user) {
        String randomId = Generator.genUUID();
        UpdatePhotoRequest request = UpdatePhotoRequest.newBuilder()
            .setId(randomId)
            .setUserId(user.getIdToStr())
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.updatePhoto(request), "NOT_FOUND", randomId);
    }
}

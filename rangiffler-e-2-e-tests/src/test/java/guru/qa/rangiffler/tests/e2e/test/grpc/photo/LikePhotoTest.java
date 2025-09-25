package guru.qa.rangiffler.tests.e2e.test.grpc.photo;

import guru.qa.rangiffler.grpc.photo.LikePhotoRequest;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TPhoto;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagPhotoService;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.Images;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.utils.Generator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

@TagPhotoService
@FeatureTravel
@DisplayName("[GRPC] Photo.likePhoto")
class LikePhotoTest extends PhotoTestBase {

    @TUser(
        photos = @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO)
    )
    @Test
    @DisplayName("[GRPC] Проверка проставление лайка")
    void shouldLikeUserPhotoTest(TestUser user) {
        String photoId = user.getPhotos().getFirst().getIdToStr();
        String userId = user.getIdToStr();

        LikePhotoRequest likeRequest = LikePhotoRequest.newBuilder()
            .setUserId(userId)
            .setPhotoId(photoId)
            .build();

        PHOTO_SERVICE_STUB.likePhoto(likeRequest);

        assertLikeIs(photoId, likes -> likes.size() == 1);
    }


    @TUser(
        photos = @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO)
    )
    @Test
    @DisplayName("[GRPC] Проверка снятия лайка")
    void shouldRemoveLikeFromPhotoTest(TestUser user) {
        String photoId = user.getPhotos().getFirst().getIdToStr();
        String userId = user.getIdToStr();

        LikePhotoRequest likeRequest = LikePhotoRequest.newBuilder()
            .setUserId(userId)
            .setPhotoId(photoId)
            .build();

        PHOTO_SERVICE_STUB.likePhoto(likeRequest);

        assertLikeIs(photoId, likes -> likes.size() == 1);

        PHOTO_SERVICE_STUB.likePhoto(likeRequest);

        assertLikeIs(photoId, List::isEmpty);
    }

    @TUser(
        photos = @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO)
    )
    @Test
    @DisplayName("[GRPC] Проверка проставление лайка с несуществующим Photo ID")
    void shouldFailWhenLikingNonExistentPhotoTest(TestUser user) {
        String photoId = Generator.genUUID();
        String userId = user.getIdToStr();

        LikePhotoRequest likeRequest = LikePhotoRequest.newBuilder()
            .setUserId(userId)
            .setPhotoId(photoId)
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.likePhoto(likeRequest), "NOT_FOUND", photoId);
    }
}

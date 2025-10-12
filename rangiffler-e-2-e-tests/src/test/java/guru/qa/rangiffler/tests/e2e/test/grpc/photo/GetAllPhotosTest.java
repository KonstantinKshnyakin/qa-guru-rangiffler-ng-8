package guru.qa.rangiffler.tests.e2e.test.grpc.photo;

import guru.qa.rangiffler.grpc.photo.PhotoRequest;
import guru.qa.rangiffler.grpc.photo.PhotoResponse;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

@TagPhotoService
@FeatureTravel
@DisplayName("[GRPC] Photo.getPhotos")
class GetAllPhotosTest extends PhotoTestBase {

    @TUser(
        photos = {
            @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO),
            @TPhoto(countryCode = Countries.US, image = Images.CALIFORNIA_PHOTO)
        })
    @Test
    @DisplayName("[GRPC] Проверка получения всех фотокарточек пользователя")
    void shouldFetchUserPhotosTest(TestUser user) {
        String userId = user.getIdToStr();
        List<TestPhoto> photos = user.getPhotos();

        PhotoRequest request = PhotoRequest.newBuilder()
            .addAllUserIds(List.of(userId))
            .setPage(0)
            .setSize(10)
            .build();

        PhotoResponse response = PHOTO_SERVICE_STUB.getPhotos(request);
        assertPhotoResponse(photos, false, response);
    }

    @TUser(
        friends = @TUsers(
            quantity = 2,
            userDetails = {
                @TUsDetails(photos = @TPhoto(countryCode = Countries.MX, image = Images.CHINA_PHOTO)),
                @TUsDetails(photos = @TPhoto(countryCode = Countries.CA, image = Images.CALIFORNIA_PHOTO))
            }
        ),
        photos = {
            @TPhoto(countryCode = Countries.CN, image = Images.CHINA_PHOTO)
        }
    )
    @Test
    @DisplayName("[GRPC] Проверка получения всех фотокарточек друзей пользователя")
    void shouldFetchPhotosWithFriendsTest(TestUser user) {
        TestUser friend1 = user.getFriends().get(0);
        TestUser friend2 = user.getFriends().get(1);
        PhotoRequest request = PhotoRequest.newBuilder()
            .addAllUserIds(List.of(
                user.getIdToStr(),
                friend1.getIdToStr(),
                friend2.getIdToStr())
            )
            .setPage(0)
            .setSize(10)
            .build();


        PhotoResponse response = PHOTO_SERVICE_STUB.getPhotos(request);

        List<TestPhoto> photos = new ArrayList<>();
        photos.addAll(user.getPhotos());
        photos.addAll(friend1.getPhotos());
        photos.addAll(friend2.getPhotos());
        assertPhotoResponse(photos, false, response);
    }

    @Test
    @DisplayName("[GRPC] Проверка получения фото с невалидным User ID")
    void shouldFetchPhotosWithInvalidUserIdTest() {
        final PhotoRequest request = PhotoRequest.newBuilder()
            .addAllUserIds(List.of("invalid-user-id"))
            .setPage(0)
            .setSize(10)
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.getPhotos(request));
    }

    @Test
    @DisplayName("[GRPC] Проверка получения фото с пустым User ID")
    void shouldFetchPhotosWithEmptyRequestTest() {
        final PhotoRequest request = PhotoRequest.newBuilder()
            .setPage(0)
            .setSize(10)
            .build();

        PhotoResponse response = PHOTO_SERVICE_STUB.getPhotos(request);

        assertPhotoResponse(List.of(), false, response);
    }


    @Test
    @DisplayName("[GRPC] Проверка получения фото с page size 10000")
    void shouldFetchPhotosWithTooLargePageSizeTest() {
        final PhotoRequest request = PhotoRequest.newBuilder()
            .addAllUserIds(List.of("valid-user-id"))
            .setPage(0)
            .setSize(10000)
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.getPhotos(request));
    }


    @Test
    @DisplayName("[GRPC] Проверка получения фото с несуществующим friend ID")
    void shouldFetchPhotosWithNonExistingFriendIdTest() {
        final PhotoRequest request = PhotoRequest.newBuilder()
            .addAllUserIds(List.of("valid-user-id", "non-existing-friend-id"))
            .setPage(0)
            .setSize(10)
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.getPhotos(request));
    }
}

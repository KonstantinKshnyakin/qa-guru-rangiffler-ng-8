package guru.qa.rangiffler.tests.e2e.test.grpc.photo;

import guru.qa.rangiffler.grpc.photo.CountryStatisticResponse;
import guru.qa.rangiffler.grpc.photo.StatisticRequest;
import guru.qa.rangiffler.grpc.photo.StatisticResponse;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TPhoto;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagPhotoService;
import guru.qa.rangiffler.tests.e2e.testdata.Images;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import io.grpc.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static guru.qa.rangiffler.tests.e2e.testdata.Countries.CA;
import static guru.qa.rangiffler.tests.e2e.testdata.Countries.CN;
import static org.junit.jupiter.api.Assertions.assertEquals;

@TagPhotoService
@FeatureTravel
@DisplayName("[GRPC] Photo.getStatistic")
class GetStatisticTest extends PhotoTestBase {

    @TUser(
        photos = {
            @TPhoto(countryCode = CN, image = Images.CHINA_PHOTO),
            @TPhoto(countryCode = CN, image = Images.CHINA_PHOTO),
            @TPhoto(countryCode = CA, image = Images.CHINA_PHOTO)
        }
    )
    @Test
    @DisplayName("[GRPC] Проверка статистики")
    void shouldGetStatisticTest(TestUser user) {
        String userId = user.getIdToStr();
        StatisticRequest request = StatisticRequest.newBuilder()
            .addAllUserIds(List.of(userId))
            .build();
        StatisticResponse response = PHOTO_SERVICE_STUB.getStatistic(request);

        CountryStatisticResponse cnStat = buildCountryStat(CN.getCode(), 2);
        CountryStatisticResponse caStat = buildCountryStat(CA.getCode(), 1);
        assertStatisticResponse(List.of(cnStat, caStat), response);
    }

    @Test
    @DisplayName("[GRPC] Проверка получения статистики с неверным ID пользователя")
    void shouldGetStatisticWithInvalidUserIdTest() {
        StatisticRequest request = StatisticRequest.newBuilder()
            .addAllUserIds(List.of("invalid-user-id"))
            .build();

        assertGrpcException(() -> PHOTO_SERVICE_STUB.getStatistic(request), Status.Code.ABORTED);
    }

    @Test
    @DisplayName("[GRPC] Проверка получения статистики с пустым списком пользователя")
    void shouldGetStatisticWithEmptyUserListTest() {
        StatisticRequest request = StatisticRequest.newBuilder()
            .addAllUserIds(List.of())
            .build();

        StatisticResponse response = PHOTO_SERVICE_STUB.getStatistic(request);

        assertEquals(0, response.getStatisticCount());
    }
}

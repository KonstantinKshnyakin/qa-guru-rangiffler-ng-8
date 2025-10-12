package guru.qa.rangiffler.tests.e2e.test.grpc.photo;


import com.google.inject.Inject;
import guru.qa.rangiffler.grpc.photo.*;
import guru.qa.rangiffler.grpc.photo.PhotoServiceGrpc.PhotoServiceBlockingStub;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.LikeEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.PhotoEntity;
import guru.qa.rangiffler.tests.e2e.db.repository.PhotoRepository;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.GrpcTest;
import guru.qa.rangiffler.tests.e2e.mapper.PhotoMapper;
import guru.qa.rangiffler.tests.e2e.testdata.TestPhoto;
import guru.qa.rangiffler.tests.e2e.utils.AwaitUtil;
import guru.qa.rangiffler.tests.e2e.utils.GrpcLogInterceptor;
import io.grpc.Channel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.qameta.allure.grpc.AllureGrpc;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;
import static org.junit.jupiter.api.Assertions.*;

@GrpcTest
public abstract class PhotoTestBase {

    @Inject
    protected PhotoRepository photoRepository;

    private static final Channel channel = ManagedChannelBuilder
        .forAddress(CFG.photoHost(), CFG.photoPort())
        .intercept(new GrpcLogInterceptor())
        .intercept(new AllureGrpc())
        .usePlaintext()
        .build();

    protected static final PhotoServiceBlockingStub PHOTO_SERVICE_STUB = PhotoServiceGrpc.newBlockingStub(channel);

    protected void assertLikeIs(
        String photoId,
        Predicate<List<LikeEntity>> predicate
    ) {
        AwaitUtil.awaitAndAssert(
            () -> {
                List<LikeEntity> optLikes = photoRepository.findLikesByPhotoId(photoId);
                return predicate.test(optLikes);
            }
        );
    }

    protected void assertPhotoIs(
        String photoId,
        Predicate<Optional<PhotoEntity>> predicate
    ) {
        AwaitUtil.awaitAndAssert(
            () -> {
                Optional<PhotoEntity> optPhotoById = photoRepository.findPhotoById(photoId);
                return predicate.test(optPhotoById);
            }
        );
    }

    protected void assertPhotoIsNotPresent(String photoId) {
        assertPhotoIs(photoId, Optional::isEmpty);
    }

    protected void assertPhotoIsPresent(String photoId) {
        assertPhotoIs(photoId, Optional::isPresent);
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

    protected StatusRuntimeException assertGrpcException(Executable executable, Status.Code grpcStatusCode) {
        StatusRuntimeException exception = assertThrows(StatusRuntimeException.class, executable,
            "Ожидается ошибка GRPC вызова");
        assertEquals(grpcStatusCode, exception.getStatus().getCode(), "Ожидалась ошибка " + grpcStatusCode);
        return exception;
    }

    protected void assertPhoto(TestPhoto expPhoto, PhotoEntity actPhoto) {
        assertAll("Проверка обновленного фото",
            () -> assertEquals(expPhoto.getIdToStr(), actPhoto.getId().toString(), "ID фото не совпадает"),
            () -> assertEquals(expPhoto.getUserId(), actPhoto.getUserId(), "ID юзера не совпадает"),
            () -> assertArrayEquals(expPhoto.getPhoto(), actPhoto.getPhoto(), "Фото не совпадает"),
            () -> assertEquals(expPhoto.getDescription(), actPhoto.getDescription(), "Описание фото не совпадает"),
            () -> assertEquals(expPhoto.getCountryCode(), actPhoto.getCountryCode(), "ID страны не совпадает")
        );
    }

    protected void assertPhotoResponse(List<TestPhoto> photoContains, boolean expHashNext, PhotoResponse response) {
        Assertions.assertAll(
            () -> Assertions.assertEquals(photoContains.size(), response.getPhotosCount(), "Некорректное количество друзей в ответе"),
            () -> Assertions.assertEquals(expHashNext, response.getHasNext(), "Не должно быть следующей страницы"),
            () -> assertPhotoPresent(photoContains, response)
        );
    }

    private void assertPhotoPresent(List<TestPhoto> expPhotos, PhotoResponse response) {
        if (!CollectionUtils.isEmpty(expPhotos)) {
            List<Photo> photosList = response.getPhotosList();
            for (TestPhoto expPhoto : expPhotos) {
                Assertions.assertTrue(
                    photosList.stream().anyMatch(photo -> photoEquals(photo, PhotoMapper.toMessage(expPhoto))),
                    "Ожидали фото " + expPhoto + " в ответе"
                );
            }
        } else {
            Assertions.assertTrue(response.getPhotosList().isEmpty(), "Ожидали пустой список пользователей");
        }
    }

    private boolean photoEquals(Photo actual, Photo expected) {
        return Objects.equals(actual.getId(), expected.getId())
            && Objects.equals(actual.getCountryCode(), expected.getCountryCode())
            && Objects.equals(actual.getDescription(), expected.getDescription())
            && Arrays.equals(actual.getSrc().toByteArray(), expected.getSrc().toByteArray())
            && Objects.equals(actual.getLikes(), expected.getLikes());
    }

    protected void assertStatisticResponse(List<CountryStatisticResponse> expStatistics, StatisticResponse response) {
        assertEquals(expStatistics.size(), response.getStatisticCount());
        List<CountryStatisticResponse> statisticList = response.getStatisticList();
        if (!CollectionUtils.isEmpty(expStatistics)) {
            for (CountryStatisticResponse expStatistic : expStatistics) {
                Assertions.assertTrue(
                    statisticList.contains(expStatistic),
                    "Ожидали статистику " + expStatistic + " в ответе"
                );
            }
        } else {
            Assertions.assertTrue(statisticList.isEmpty());
        }
    }

    protected CountryStatisticResponse buildCountryStat(String countryCode, int count) {
        return CountryStatisticResponse.newBuilder()
            .setCountryCode(countryCode)
            .setCount(count)
            .build();
    }
}

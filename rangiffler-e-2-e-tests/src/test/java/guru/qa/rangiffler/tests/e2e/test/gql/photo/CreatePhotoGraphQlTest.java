package guru.qa.rangiffler.tests.e2e.test.gql.photo;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.test.gql.BaseGraphQlTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rangiffler.CreatePhotoMutation;
import rangiffler.type.CountryInput;
import rangiffler.type.PhotoInput;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@FeatureTravel
@DisplayName("[GraphQL] photo")
public class CreatePhotoGraphQlTest extends BaseGraphQlTest {

    @Test
    @TUser
    @DisplayName("[GraphQL] Проверка успешного создания фотокарточки")
    void shouldCreatePhotoTest() {
        CreatePhotoMutation mutation = CreatePhotoMutation.builder()
            .input(PhotoInput.builder()
                .country(CountryInput.builder().code("ru").build())
                .description("111111")
                .src("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgA")
                .build())
            .build();

        CreatePhotoMutation.Data data = executeSuccessMutation(mutation);

        CreatePhotoMutation.Photo photo = data.photo;
        Assertions.assertAll(
            () -> assertNotNull(photo, "Фото не найдено в ответе"),
            () -> assertNotNull(photo.id, "ID фото отсутствует"),
            () -> assertNotNull(photo.src, "Источник изображения отсутствует"),
            () -> assertNotNull(photo.country, "Данные о стране отсутствуют"),
            () -> assertEquals("ru", photo.country.code, "Код страны неверный"),
            () -> assertNotNull(photo.country.name, "Название страны отсутствует"),
            () -> assertNotNull(photo.country.flag, "Флаг страны отсутствует"),
            () -> assertEquals("111111", photo.description, "Описание фото неверное"),
            () -> assertNotNull(photo.likes, "Данные о лайках отсутствуют"),
            () -> assertEquals(0, photo.likes.total, "Количество лайков неверное")
        );
    }
}
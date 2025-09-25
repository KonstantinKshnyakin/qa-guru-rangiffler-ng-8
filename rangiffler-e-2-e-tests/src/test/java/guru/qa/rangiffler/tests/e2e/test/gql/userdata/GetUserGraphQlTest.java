package guru.qa.rangiffler.tests.e2e.test.gql.userdata;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.test.gql.BaseGraphQlTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rangiffler.GetUserQuery;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@FeaturePeople
@DisplayName("[GraphQL] user")
public class GetUserGraphQlTest extends BaseGraphQlTest {

    @Test
    @TUser
    @DisplayName("[GraphQL] Проверка получения информации о пользователе")
    void shouldGetUserTest() {
        GetUserQuery.Data data = executeSuccessQuery(new GetUserQuery());
        GetUserQuery.User user = data.user;
        assertNotNull(user, "Пользователь не найден в ответе");
        Assertions.assertAll(
            () -> assertNotNull(user.id, "ID пользователя отсутствует"),
            () -> assertNotNull(user.username, "Username отсутствует"),
            () -> assertNotNull(user.firstname, "Имя отсутствует"),
            () -> assertNotNull(user.surname, "Фамилия отсутствует"),
            () -> assertNotNull(user.avatar, "Аватар отсутствует")
        );
    }
}
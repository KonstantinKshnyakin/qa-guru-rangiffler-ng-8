package guru.qa.rangiffler.tests.e2e.test.gql.people;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.test.gql.BaseGraphQlTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rangiffler.GetPeopleQuery;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@FeaturePeople
@DisplayName("[GraphQL] users")
public class GetPeopleGraphQlTest extends BaseGraphQlTest {

    @Test
    @TUser(allPeople = @TUsers(quantity = 2))
    @DisplayName("[GraphQL] Проверка получения списка всех людей")
    void shouldGetPeopleUserListTest() {
        GetPeopleQuery.Data data = executeSuccessQuery(new GetPeopleQuery());

        assertNotNull(data, "Response data should not be null");
        assertNotNull(data.users, "Outcome invitations should be present in the response");
        assertFalse(data.users.edges.isEmpty(), "Expected at least one outcome invitation");

        for (GetPeopleQuery.Edge edge : data.users.edges) {
            Assertions.assertAll(
                () -> assertNotNull(edge.node.id, "Invitation ID should not be null"),
                () -> assertNotNull(edge.node.username, "Username should not be null"),
                () -> assertNotNull(edge.node.firstname, "First name should not be null"),
                () -> assertNotNull(edge.node.surname, "Surname should not be null"),
                () -> assertNotNull(edge.node.avatar, "Avatar should not be null"),
                () -> assertNotNull(edge.node.location, "Location should not be null")
            );
        }
        Assertions.assertAll(
            () -> assertNotNull(data.users.pageInfo, "PageInfo should be present in the response"),
            () -> assertNotNull(data.users.pageInfo.hasPreviousPage, "hasPreviousPage should not be null"),
            () -> assertNotNull(data.users.pageInfo.hasNextPage, "hasNextPage should not be null")
        );
    }
}
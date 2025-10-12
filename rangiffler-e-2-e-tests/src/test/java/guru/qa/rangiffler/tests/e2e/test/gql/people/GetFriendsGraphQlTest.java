package guru.qa.rangiffler.tests.e2e.test.gql.people;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.test.gql.BaseGraphQlTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rangiffler.GetFriendsQuery;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@FeaturePeople
@DisplayName("[GraphQL] user")
public class GetFriendsGraphQlTest extends BaseGraphQlTest {

    @Test
    @TUser(friends = @TUsers(quantity = 2))
    @DisplayName("[GraphQL] Проверка получения списка друзей")
    void shouldGetFriendsListUserTest() {
        GetFriendsQuery.Data data = executeSuccessQuery(new GetFriendsQuery());

        assertNotNull(data, "Response data should not be null");
        assertNotNull(data.user.friends, "Outcome invitations should be present in the response");
        assertFalse(data.user.friends.edges.isEmpty(), "Expected at least one outcome invitation");

        for (GetFriendsQuery.Edge edge : data.user.friends.edges) {
            Assertions.assertAll(
                () -> assertNotNull(edge.node.id, "Invitation ID should not be null"),
                () -> assertNotNull(edge.node.username, "Username should not be null"),
                () -> assertNotNull(edge.node.firstname, "First name should not be null"),
                () -> assertNotNull(edge.node.surname, "Surname should not be null"),
                () -> assertNotNull(edge.node.avatar, "Avatar should not be null"),
                () -> assertNotNull(edge.node.location, "Location should not be null"),
                () -> assertNotNull(edge.node.friendStatus, "Friend status should not be null")
            );
        }
        Assertions.assertAll(
            () -> assertNotNull(data.user.friends.pageInfo, "PageInfo should be present in the response"),
            () -> assertNotNull(data.user.friends.pageInfo.hasPreviousPage, "hasPreviousPage should not be null"),
            () -> assertNotNull(data.user.friends.pageInfo.hasNextPage, "hasNextPage should not be null")
        );
    }
}
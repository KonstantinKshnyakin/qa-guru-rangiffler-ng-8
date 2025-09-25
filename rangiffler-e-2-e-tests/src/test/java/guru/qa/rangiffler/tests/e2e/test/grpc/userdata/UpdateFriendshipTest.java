package guru.qa.rangiffler.tests.e2e.test.grpc.userdata;

import guru.qa.rangiffler.grpc.userdata.FriendStatus;
import guru.qa.rangiffler.grpc.userdata.FriendshipAction;
import guru.qa.rangiffler.grpc.userdata.UpdateFriendshipRequest;
import guru.qa.rangiffler.grpc.userdata.User;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUsers;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeaturePeople;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagUserdataService;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.utils.Generator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@TagUserdataService
@FeaturePeople
@DisplayName("[GRPC] Userdata.updateFriendship")
class UpdateFriendshipTest extends UserdataTestBase {

    @TUser(allPeople = @TUsers(quantity = 1))
    @Test
    @DisplayName("[GRPC] Проверка отправка заявки в друзья")
    void shouldSendFriendTest(TestUser testUser) {
        TestUser allPeopleUser = testUser.getAllPeople().getFirst();
        String currentUserId = testUser.getIdToStr();
        String otherUserId = allPeopleUser.getIdToStr();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(currentUserId)
            .setOtherUserId(otherUserId)
            .setAction(FriendshipAction.ADD)
            .build();

        User response = USERDATA_SERVICE_STUB.updateFriendship(request);
        assertUser(allPeopleUser, response, FriendStatus.INVITATION_SENT);
        assertFriendshipState(currentUserId, otherUserId, FriendshipStatus.PENDING);
    }

    @TUser(incomeInvite = @TUsers(quantity = 1))
    @Test
    @DisplayName("[GRPC] Проверка принятия заявки в друзья")
    void shouldAcceptFriendTest(TestUser testUser) {
        TestUser inviter = testUser.getIncomeInvitations().getFirst();
        String currentUserId = testUser.getIdToStr();
        String otherUserId = inviter.getIdToStr();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(currentUserId)
            .setOtherUserId(otherUserId)
            .setAction(FriendshipAction.ACCEPT)
            .build();

        User response = USERDATA_SERVICE_STUB.updateFriendship(request);
        assertUser(inviter, response, FriendStatus.FRIEND);
        assertFriendshipState(otherUserId, currentUserId, FriendshipStatus.ACCEPTED);
    }

    @TUser(incomeInvite = @TUsers(quantity = 1))
    @Test
    @DisplayName("[GRPC] Проверка отклонения заявки в друзья")
    void shouldRejectFriendTest(TestUser testUser) {
        TestUser inviter = testUser.getIncomeInvitations().getFirst();
        String currentUserId = testUser.getIdToStr();
        String otherUserId = inviter.getIdToStr();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(testUser.getId().toString())
            .setOtherUserId(inviter.getId().toString())
            .setAction(FriendshipAction.REJECT)
            .build();

        User response = USERDATA_SERVICE_STUB.updateFriendship(request);
        assertUser(inviter, response, FriendStatus.NOT_FRIEND);
        assertFriendshipNotPresent(otherUserId, currentUserId);
    }

    @TUser(friends = @TUsers(quantity = 1))
    @Test
    @DisplayName("[GRPC] Проверка удаления из друзей")
    void shouldDeleteFriendTest(TestUser testUser) {
        TestUser friend = testUser.getFriends().getFirst();
        String currentUserId = testUser.getIdToStr();
        String otherUserId = friend.getIdToStr();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(testUser.getId().toString())
            .setOtherUserId(friend.getId().toString())
            .setAction(FriendshipAction.DELETE)
            .build();

        User response = USERDATA_SERVICE_STUB.updateFriendship(request);
        assertUser(friend, response, FriendStatus.NOT_FRIEND);
        assertFriendshipNotPresent(otherUserId, currentUserId);
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка отправки заявки в друзья с несуществующим получателем")
    void shouldSendFriendRequestToNonExistentUserTest(TestUser testUser) {
        String nonExistentUserId = Generator.genUUID();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(testUser.getId().toString())
            .setOtherUserId(nonExistentUserId)
            .setAction(FriendshipAction.ADD)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.updateFriendship(request));
    }

    @TUser(allPeople = @TUsers(quantity = 1))
    @Test
    @DisplayName("[GRPC] Проверка отправки заявки в друзья от несуществующего пользователя")
    void shouldSendFriendRequestFromNonExistentUserTest(TestUser testUser) {
        String nonExistentUserId = Generator.genUUID();
        TestUser allPeopleUser = testUser.getAllPeople().getFirst();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(nonExistentUserId)
            .setOtherUserId(allPeopleUser.getIdToStr())
            .setAction(FriendshipAction.ADD)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.updateFriendship(request));
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка принятия заявки, когда приглашение отсутствует")
    void shouldAcceptFriendRequestWithoutInvitationTest(TestUser user) {
        String randomInviterId = Generator.genUUID();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(user.getIdToStr())
            .setOtherUserId(randomInviterId)
            .setAction(FriendshipAction.ACCEPT)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.updateFriendship(request));
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка отклонения заявки, когда приглашение отсутствует")
    void shouldRejectFriendRequestWithoutInvitationTest(TestUser user) {
        String randomInviterId = Generator.genUUID();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(user.getIdToStr())
            .setOtherUserId(randomInviterId)
            .setAction(FriendshipAction.REJECT)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.updateFriendship(request));
    }

    @TUser
    @Test
    @DisplayName("[GRPC] Проверка удаления несуществующей дружбы")
    void shouldDeleteFriendWhenNotFriendsTest(TestUser user) {
        String nonFriendId = Generator.genUUID();

        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(user.getIdToStr())
            .setOtherUserId(nonFriendId)
            .setAction(FriendshipAction.DELETE)
            .build();

        assertGrpcException(() -> USERDATA_SERVICE_STUB.updateFriendship(request));
    }
}

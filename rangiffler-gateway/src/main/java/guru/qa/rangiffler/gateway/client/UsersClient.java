package guru.qa.rangiffler.gateway.client;

import com.google.protobuf.ByteString;
import guru.qa.rangiffler.gateway.mapper.UserMapper;
import guru.qa.rangiffler.gateway.model.FriendshipInput;
import guru.qa.rangiffler.gateway.model.GqlUser;
import guru.qa.rangiffler.gateway.model.UserInput;
import guru.qa.rangiffler.grpc.userdata.*;
import guru.qa.rangiffler.grpc.userdata.UserdataServiceGrpc.UserdataServiceBlockingStub;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Component
public class UsersClient {

    @GrpcClient("grpcUserdataClient")
    private UserdataServiceBlockingStub userdataServiceStub;
    @Autowired
    private final CountryClient countryClient;

    public GqlUser getUserByName(String username) {
        UsernameRequest request = UsernameRequest.newBuilder().setUsername(username).build();
        return UserMapper.fromGrpcMessage(userdataServiceStub.getUserByUsername(request));
    }

    public String getUserIdByName(String username) {
        UsernameRequest request = UsernameRequest.newBuilder().setUsername(username).build();
        return userdataServiceStub.getUserIdByUsername(request).getUserId();
    }

    public GqlUser getUserById(UUID id) {
        UserByIdRequest request = UserByIdRequest.newBuilder().setId(id.toString()).build();
        return UserMapper.fromGrpcMessage(userdataServiceStub.getUserById(request));
    }

    public List<String> getUserFriendsIds(String username) {
        UsernameRequest request = UsernameRequest.newBuilder().setUsername(username).build();
        return userdataServiceStub.getFriendsIds(request).getFriendIdsList();
    }

    public Slice<GqlUser> getAllUsers(String username, int page, int size, String searchQuery) {
        return fetchUsers(username, page, size, searchQuery, UsersRequestType.ALL);
    }

    public Slice<GqlUser> getFriends(String username, int page, int size, String searchQuery) {
        return fetchUsers(username, page, size, searchQuery, UsersRequestType.FRIENDS);
    }

    public Slice<GqlUser> getIncomeInvitations(String username, int page, int size, String searchQuery) {
        return fetchUsers(username, page, size, searchQuery, UsersRequestType.INCOME_INVITE);
    }

    public Slice<GqlUser> getOutcomeInvitations(String username, int page, int size, String searchQuery) {
        return fetchUsers(username, page, size, searchQuery, UsersRequestType.OUTCOME_INVITE);
    }

    public GqlUser updateUser(String username, UserInput userInput) {
        User request = User.newBuilder()
            .setUsername(username)
            .setFirstname(userInput.firstname())
            .setLastname(userInput.surname())
            .setAvatar(ByteString.copyFrom(userInput.avatar().getBytes(StandardCharsets.UTF_8)))
            .setCountryCode(userInput.location().code())
            .build();

        return UserMapper.fromGrpcMessage(userdataServiceStub.updateUser(request));
    }

    public GqlUser updateFriendshipStatus(String username, FriendshipInput friendshipInput) {
        String userId = getUserIdByName(username);
        UpdateFriendshipRequest request = UpdateFriendshipRequest.newBuilder()
            .setCurrentUserId(userId)
            .setOtherUserId(friendshipInput.user())
            .setAction(FriendshipAction.valueOf(friendshipInput.action().name()))
            .build();

        return UserMapper.fromGrpcMessage(userdataServiceStub.updateFriendship(request));
    }

    private Slice<GqlUser> fetchUsers(String username,
                                      int page,
                                      int size,
                                      String searchQuery,
                                      UsersRequestType type) {

        UsersRequest request = UsersRequest.newBuilder()
            .setType(type)
            .setUsername(username)
            .setPage(page)
            .setSize(size)
            .setSearchQuery(searchQuery)
            .build();

        UsersResponse response = userdataServiceStub.getUsers(request);

        List<GqlUser> users = response.getUsersList().stream()
            .map(UserMapper::fromGrpcMessage)
            .toList();

        return !users.isEmpty()
            ? new SliceImpl<>(users, PageRequest.of(page, size), response.getHasNext())
            : null;
    }
}

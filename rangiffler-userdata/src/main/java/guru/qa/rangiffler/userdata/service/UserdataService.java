package guru.qa.rangiffler.userdata.service;


import guru.qa.rangiffler.grpc.userdata.*;
import guru.qa.rangiffler.userdata.data.FriendshipEntity;
import guru.qa.rangiffler.userdata.data.FriendshipStatus;
import guru.qa.rangiffler.userdata.data.UserEntity;
import guru.qa.rangiffler.userdata.data.repository.FriendshipRepository;
import guru.qa.rangiffler.userdata.data.repository.UserRepository;
import guru.qa.rangiffler.userdata.exception.FriendshipNotFoundException;
import guru.qa.rangiffler.userdata.exception.FriendshipRequestNotFoundException;
import guru.qa.rangiffler.userdata.exception.UserNotFoundException;
import guru.qa.rangiffler.userdata.mapper.UserEntityMapper;
import guru.qa.rangiffler.userdata.model.KafkaUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserdataService {

    private static final Map<UsersRequestType, FriendStatus> FRIEND_STATUS_BY_REQUEST_TYPE = Map.of(
        UsersRequestType.FRIENDS, FriendStatus.FRIEND,
        UsersRequestType.INCOME_INVITE, FriendStatus.INVITATION_RECEIVED,
        UsersRequestType.OUTCOME_INVITE, FriendStatus.INVITATION_SENT
    );

    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    public UsersResponse getUsers(UsersRequest request) {
        UsersRequestType requestType = request.getType();
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        String searchQuery = request.getSearchQuery();
        UserEntity user = findUserByUsernameOrThrow(request.getUsername());

        Page<UserEntity> usersPage;
        if (requestType == UsersRequestType.OUTCOME_INVITE) {
            usersPage = userRepository.findOutcomeInvitations(user, searchQuery, pageable);
        } else if (requestType == UsersRequestType.INCOME_INVITE) {
            usersPage = userRepository.findIncomeInvitations(user, searchQuery, pageable);
        } else if (requestType == UsersRequestType.ALL) {
            usersPage = userRepository.findAll(user, searchQuery, pageable);
        } else if (requestType == UsersRequestType.FRIENDS) {
            usersPage = userRepository.findFriend(user, searchQuery, pageable);
        } else {
            throw new IllegalArgumentException("Invalid type: " + requestType);
        }
        List<User> users;
        if (requestType == UsersRequestType.ALL) {
            users = mapUsersWithFriendStatus(user, usersPage.toList());
        } else {
            FriendStatus status = FRIEND_STATUS_BY_REQUEST_TYPE.get(requestType);
            users = usersPage.stream()
                .map(u -> UserEntityMapper.toMessage(u, status))
                .toList();
        }
        return UsersResponse.newBuilder()
            .addAllUsers(users)
            .setHasNext(usersPage.hasNext())
            .build();

    }

    public User getUserByUsername(UsernameRequest request) {
        UserEntity userEntity = findUserByUsernameOrThrow(request.getUsername());
        return UserEntityMapper.toMessage(userEntity);
    }

    public UserIdResponse getUserIdByUsername(UsernameRequest request) {
        String userId = findUserByUsernameOrThrow(request.getUsername()).getId().toString();
        return UserIdResponse.newBuilder()
            .setUserId(userId)
            .build();
    }

    public User getUserById(UserByIdRequest request) {
        UserEntity userEntity = findUserByIdOrThrow(request.getId());
        return UserEntityMapper.toMessage(userEntity);
    }

    public FriendIdsResponse getFriendsIds(UsernameRequest request) {
        UserEntity userEntity = findUserByUsernameOrThrow(request.getUsername());
        List<String> userFriendIds = userRepository.findFriendsIds(userEntity).stream()
            .map(UUID::toString)
            .toList();
        return FriendIdsResponse.newBuilder()
            .addAllFriendIds(userFriendIds)
            .build();
    }

    @Transactional
    public User updateUser(User request) {
        UserEntity userEntity = findUserByUsernameOrThrow(request.getUsername());
        userEntity.setFirstname(request.getFirstname());
        userEntity.setLastname(request.getLastname());
        userEntity.setAvatar(request.getAvatar().toByteArray());
        userEntity.setCountryCode(request.getCountryCode());
        userRepository.save(userEntity);
        return UserEntityMapper.toMessage(userEntity);
    }

    @Transactional
    public void saveUser(KafkaUser kafkaUser) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(kafkaUser.username());
        userEntity.setCountryCode(kafkaUser.country());
        userRepository.save(userEntity);
    }

    @Transactional
    public User updateFriendship(UpdateFriendshipRequest request) {
        UserEntity actionAuthorUser = findUserByIdOrThrow(request.getCurrentUserId());
        UserEntity actionTargetUser = findUserByIdOrThrow(request.getOtherUserId());

        FriendshipAction action = request.getAction();
        return switch (action) {
            case ADD -> handleAddFriend(actionAuthorUser, actionTargetUser);
            case DELETE -> handleDeleteFriend(actionAuthorUser, actionTargetUser);
            case ACCEPT -> handleAcceptFriend(actionAuthorUser, actionTargetUser);
            case REJECT -> handleRejectFriend(actionAuthorUser, actionTargetUser);
            default -> throw new IllegalStateException("Unsupported action: " + action);
        };
    }

    private User handleAddFriend(UserEntity requester, UserEntity addressee) {
        FriendshipEntity friendshipEntity = new FriendshipEntity();
        friendshipEntity.setRequester(requester);
        friendshipEntity.setAddressee(addressee);
        friendshipEntity.setStatus(FriendshipStatus.PENDING);
        friendshipEntity.setCreatedDate(LocalDate.now());
        friendshipRepository.saveAndFlush(friendshipEntity);

        return UserEntityMapper.toMessage(addressee, FriendStatus.INVITATION_SENT);
    }

    private User handleDeleteFriend(UserEntity requester, UserEntity addressee) {
        FriendshipEntity friendshipEntity = friendshipRepository.findFriendship(requester, addressee)
            .orElseThrow(() -> new FriendshipNotFoundException(requester.getUsername(), addressee.getUsername()));
        friendshipRepository.delete(friendshipEntity);

        return UserEntityMapper.toMessage(addressee, FriendStatus.NOT_FRIEND);
    }

    private User handleAcceptFriend(UserEntity requester, UserEntity addressee) {
        FriendshipEntity friendshipEntity = friendshipRepository.findByRequesterAndAddresseeAndStatus(
                addressee, requester, FriendshipStatus.PENDING)
            .orElseThrow(() -> new FriendshipRequestNotFoundException(addressee.getUsername(), requester.getUsername()));
        friendshipEntity.setStatus(FriendshipStatus.ACCEPTED);
        friendshipRepository.saveAndFlush(friendshipEntity);

        return UserEntityMapper.toMessage(addressee, FriendStatus.FRIEND);
    }

    private User handleRejectFriend(UserEntity requester, UserEntity addressee) {
        FriendshipEntity friendshipEntity = friendshipRepository.findByRequesterAndAddresseeAndStatus(
                addressee, requester, FriendshipStatus.PENDING)
            .orElseThrow(() -> new FriendshipRequestNotFoundException(addressee.getUsername(), requester.getUsername()));
        friendshipRepository.delete(friendshipEntity);

        return UserEntityMapper.toMessage(addressee, FriendStatus.NOT_FRIEND);
    }

    private List<User> mapUsersWithFriendStatus(UserEntity currentUser, List<UserEntity> otherUsers) {
        List<FriendshipEntity> friendships = friendshipRepository.findFriendships(currentUser, otherUsers);
        Map<UUID, FriendshipEntity> friendshipMap = friendships.stream()
            .collect(Collectors.toMap(
                (FriendshipEntity f) -> f.getRequester().getId().equals(currentUser.getId())
                    ? f.getAddressee().getId()
                    : f.getRequester().getId(),
                Function.identity()));
        return otherUsers.stream()
            .map(userEntity -> {
                FriendshipEntity friendshipEntity = friendshipMap.get(userEntity.getId());
                FriendStatus friendStatus = getFriendStatus(currentUser, friendshipEntity);
                return UserEntityMapper.toMessage(userEntity, friendStatus);
            })
            .toList();
    }

    private static FriendStatus getFriendStatus(UserEntity currentUser, FriendshipEntity friendshipEntity) {
        FriendStatus friendStatus;
        if (friendshipEntity == null) {
            friendStatus = FriendStatus.NOT_FRIEND;
        } else if (friendshipEntity.getStatus() == FriendshipStatus.ACCEPTED) {
            friendStatus = FriendStatus.FRIEND;
        } else if (friendshipEntity.getRequester().getId().equals(currentUser.getId())) {
            friendStatus = FriendStatus.INVITATION_SENT;
        } else {
            friendStatus = FriendStatus.INVITATION_RECEIVED;
        }
        return friendStatus;
    }

    private UserEntity findUserByUsernameOrThrow(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new UserNotFoundException(username));
    }

    private UserEntity findUserByIdOrThrow(String userId) {
        return userRepository.findById(UUID.fromString(userId))
            .orElseThrow(() -> new UserNotFoundException(userId));
    }
}

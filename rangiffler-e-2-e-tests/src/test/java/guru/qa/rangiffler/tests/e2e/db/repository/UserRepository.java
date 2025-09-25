package guru.qa.rangiffler.tests.e2e.db.repository;


import guru.qa.rangiffler.tests.e2e.db.entity.auth.AuthUserEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.UserdataUserEntity;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    AuthUserEntity createAuthUser(AuthUserEntity user);

    UserdataUserEntity createInUserdata(UserdataUserEntity user);

    void deleteInAuthById(UUID id);

    void deleteUser(UUID userdataUserId);

    void deleteInAuthByUsername(String username);

    void deleteInUserdataById(UUID id);

    void deleteInUserdataByUsername(String username);

    UserdataUserEntity findUserdataById(UUID id);

    UserdataUserEntity findRequiredByUsername(String username);

    void createFriendship(UUID requesterId, UUID addresseeId, LocalDateTime createdDate, FriendshipStatus friendshipStatus);

    default void createFriendship(UUID requesterId, UUID addresseeId, Boolean isPending) {
        createFriendship(
            requesterId,
            addresseeId,
            LocalDateTime.now(),
            isPending ? FriendshipStatus.PENDING : FriendshipStatus.ACCEPTED
        );
    }

    Optional<FriendshipEntity> findFriendshipByRequesterIdAndAddresseeId(UUID requesterId, UUID addresseeId);

    default Optional<FriendshipEntity> findFriendshipByRequesterIdAndAddresseeId(String requesterId, String addresseeId) {
        return findFriendshipByRequesterIdAndAddresseeId(UUID.fromString(requesterId), UUID.fromString(addresseeId));
    }
}

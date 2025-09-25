package guru.qa.rangiffler.tests.e2e.db.repository;


import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipStatus;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipRepository {//TODO

    void createFriendship(UUID requesterId, UUID addresseeId, LocalDateTime createdDate,
                          FriendshipStatus friendshipStatus);

    Optional<FriendshipEntity> findFriendshipByRequesterIdAndAddresseeId(UUID requesterId, UUID addresseeId);

    default Optional<FriendshipEntity> findFriendshipByRequesterIdAndAddresseeId(String requesterId, String addresseeId) {
        return findFriendshipByRequesterIdAndAddresseeId(UUID.fromString(requesterId), UUID.fromString(addresseeId));
    }

    Optional<FriendshipEntity> findFriendshipByRequesterIdAndAddresseeId(UUID requesterId, UUID addresseeId,
                                                                         FriendshipStatus status);
}

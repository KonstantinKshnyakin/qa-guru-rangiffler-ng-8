package guru.qa.rangiffler.userdata.data.repository;


import guru.qa.rangiffler.userdata.data.FriendshipEntity;
import guru.qa.rangiffler.userdata.data.FriendshipStatus;
import guru.qa.rangiffler.userdata.data.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendshipRepository extends JpaRepository<FriendshipEntity, UUID> {

    Optional<FriendshipEntity> findByRequesterAndAddresseeAndStatus(UserEntity requester, UserEntity addressee,
                                                                    FriendshipStatus status);

    @Query("""
        select f from FriendshipEntity f
        where (f.requester = :user or f.addressee = :user)
        and (f.requester = :friend or f.addressee = :friend)
        """)
    Optional<FriendshipEntity> findFriendship(@Param("user") UserEntity user, @Param("friend") UserEntity friend);

    @Query("""
        select f from FriendshipEntity f
        where (f.requester in (:otherUsers) or f.addressee in (:otherUsers))
        and (f.requester = :currentUser or f.addressee = :currentUser)
        """)
    List<FriendshipEntity> findFriendships(@Param("currentUser") UserEntity currentUser,
                                           @Param("otherUsers") List<UserEntity> otherUsers);
}

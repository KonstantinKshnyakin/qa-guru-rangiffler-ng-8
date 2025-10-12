package guru.qa.rangiffler.userdata.data.repository;


import guru.qa.rangiffler.userdata.data.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    @Query("""
        select case
                 when f.requester = :user
                 then f.addressee.id
                 else f.requester.id
               end
        from FriendshipEntity f
        where f.status = guru.qa.rangiffler.userdata.data.FriendshipStatus.ACCEPTED
          and (f.requester = :user or f.addressee = :user)
        """)
    List<UUID> findFriendsIds(@Param("user") UserEntity user);

    @Query("""
        select u
        from FriendshipEntity f
        join f.requester r
        join f.addressee a
        join UserEntity u on ( (f.requester = :user and u = f.addressee)
                            or (f.addressee = :user and u = f.requester) )
        where f.status = guru.qa.rangiffler.userdata.data.FriendshipStatus.ACCEPTED
          and (lower(u.username) like lower(concat('%', :searchQuery, '%'))
            or lower(u.firstname) like lower(concat('%', :searchQuery, '%'))
            or lower(u.lastname) like lower(concat('%', :searchQuery, '%')))
        """)
    Page<UserEntity> findFriend(@Param("user") UserEntity user,
                                @Param("searchQuery") String searchQuery,
                                Pageable pageable);

    @Query("""
        select f.addressee
        from FriendshipEntity f
        where f.status = guru.qa.rangiffler.userdata.data.FriendshipStatus.PENDING
          and f.requester = :requester
          and (lower(f.addressee.username) like lower(concat('%', :searchQuery, '%'))
            or lower(f.addressee.firstname) like lower(concat('%', :searchQuery, '%'))
            or lower(f.addressee.lastname) like lower(concat('%', :searchQuery, '%')))
        """)
    Page<UserEntity> findOutcomeInvitations(@Param("requester") UserEntity requester,
                                            @Param("searchQuery") String searchQuery,
                                            Pageable pageable);

    @Query("""
        select f.requester
        from FriendshipEntity f
        where f.status = guru.qa.rangiffler.userdata.data.FriendshipStatus.PENDING
          and f.addressee = :addressee
          and (lower(f.requester.username) like lower(concat('%', :searchQuery, '%'))
            or lower(f.requester.firstname) like lower(concat('%', :searchQuery, '%'))
            or lower(f.requester.lastname) like lower(concat('%', :searchQuery, '%')))
        """)
    Page<UserEntity> findIncomeInvitations(@Param("addressee") UserEntity addressee,
                                           @Param("searchQuery") String searchQuery,
                                           Pageable pageable);

    Optional<UserEntity> findByUsername(String username);

    @Query("""
        select u from UserEntity u
        where u <> :user
          and (lower(u.username) like lower(concat('%', :searchQuery, '%'))
             or lower(u.firstname) like lower(concat('%', :searchQuery, '%'))
             or lower(u.lastname) like lower(concat('%', :searchQuery, '%')))
        """)
    Page<UserEntity> findAll(@Param("user") UserEntity user,
                             @Param("searchQuery") String searchQuery,
                             Pageable pageable);
}

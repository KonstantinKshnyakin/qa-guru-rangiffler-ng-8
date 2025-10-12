package guru.qa.rangiffler.tests.e2e.db.mapper;

import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FriendshipEntityRowMapper implements RowMapper<FriendshipEntity> {

    public static final FriendshipEntityRowMapper INSTANCE = new FriendshipEntityRowMapper();

    @Override
    public FriendshipEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        FriendshipEntity friendshipEntity = new FriendshipEntity();
        friendshipEntity.setId(rs.getObject("id", UUID.class));
        friendshipEntity.setRequesterId(rs.getObject("requester_id", UUID.class));
        friendshipEntity.setAddresseeId(rs.getObject("addressee_id", UUID.class));
        friendshipEntity.setCreatedDate(rs.getTimestamp("created_date"));
        friendshipEntity.setStatus(FriendshipStatus.valueOf(rs.getString("status")));
        return friendshipEntity;
    }
}

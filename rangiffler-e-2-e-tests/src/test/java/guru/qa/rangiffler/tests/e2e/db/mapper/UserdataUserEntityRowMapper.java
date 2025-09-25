package guru.qa.rangiffler.tests.e2e.db.mapper;

import guru.qa.rangiffler.tests.e2e.db.entity.userdata.UserdataUserEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserdataUserEntityRowMapper implements RowMapper<UserdataUserEntity> {

    public static final UserdataUserEntityRowMapper INSTANCE = new UserdataUserEntityRowMapper();

    @Override
    public UserdataUserEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        UserdataUserEntity user = new UserdataUserEntity();
        user.setId(rs.getObject("id", UUID.class));
        user.setUsername(rs.getString("username"));
        user.setFirstname(rs.getString("firstname"));
        user.setLastname(rs.getString("lastname"));
        user.setAvatar(rs.getBytes("avatar"));
        user.setCountryCode(rs.getString("country_code"));
        return user;
    }
}

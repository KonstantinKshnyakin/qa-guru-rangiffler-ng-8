package guru.qa.rangiffler.tests.e2e.db.mapper;

import guru.qa.rangiffler.tests.e2e.db.entity.auth.Authority;
import guru.qa.rangiffler.tests.e2e.db.entity.auth.AuthorityEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AuthAuthorityEntityRowMapper implements RowMapper<AuthorityEntity> {

    public static final AuthAuthorityEntityRowMapper INSTANCE = new AuthAuthorityEntityRowMapper();

    @Override
    public AuthorityEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        AuthorityEntity authority = new AuthorityEntity();
        authority.setId(rs.getObject("id", UUID.class));
        authority.setUserId(rs.getObject("user_id", UUID.class));
        authority.setAuthority(Authority.valueOf(rs.getString("authority").toUpperCase()));
        return authority;
    }
}

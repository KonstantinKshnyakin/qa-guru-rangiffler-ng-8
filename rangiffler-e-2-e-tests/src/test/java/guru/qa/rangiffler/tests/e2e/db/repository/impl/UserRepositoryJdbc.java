package guru.qa.rangiffler.tests.e2e.db.repository.impl;


import guru.qa.rangiffler.tests.e2e.db.entity.auth.AuthUserEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.auth.AuthorityEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.FriendshipStatus;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.UserdataUserEntity;
import guru.qa.rangiffler.tests.e2e.db.mapper.AuthAuthorityEntityRowMapper;
import guru.qa.rangiffler.tests.e2e.db.mapper.AuthUserEntityRowMapper;
import guru.qa.rangiffler.tests.e2e.db.mapper.FriendshipEntityRowMapper;
import guru.qa.rangiffler.tests.e2e.db.mapper.UserdataUserEntityRowMapper;
import guru.qa.rangiffler.tests.e2e.db.repository.UserRepository;
import guru.qa.rangiffler.tests.e2e.db.tpl.DataSources;
import guru.qa.rangiffler.tests.e2e.db.tpl.XaTransactionTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

public class UserRepositoryJdbc implements UserRepository {

    private final JdbcTemplate authTemplate = new JdbcTemplate(DataSources.dataSource(CFG.authJdbcUrl()));
    private final JdbcTemplate userdataTemplate = new JdbcTemplate(DataSources.dataSource(CFG.userdataJdbcUrl()));
    private final XaTransactionTemplate xaTxTemplate = new XaTransactionTemplate(CFG.authJdbcUrl(), CFG.userdataJdbcUrl());
    private final PasswordEncoder pe = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    @Override
    public AuthUserEntity createAuthUser(AuthUserEntity user) {
        return xaTxTemplate.execute(() -> {
            AuthUserEntity authUserEntity = createOnlyAuthUser(user);
            List<AuthorityEntity> authorities = createAuthority(authUserEntity.getId(), user.getAuthorities());
            authUserEntity.setAuthorities(authorities);
            return authUserEntity;
        });
    }

    private List<AuthorityEntity> createAuthority(UUID authUserId, List<AuthorityEntity> authorities) {
        String sql = """
            INSERT INTO authority (user_id, authority)
            VALUES %s
            RETURNING id, user_id, authority
            """;
        String values = authorities.stream()
            .map(a -> "(?, ?)")
            .collect(Collectors.joining(", "));

        String finalSql = sql.formatted(values);

        List<Object> params = new ArrayList<>();
        for (AuthorityEntity ga : authorities) {
            params.add(authUserId);
            params.add(ga.getAuthority().name());
        }
        return authTemplate.query(finalSql, AuthAuthorityEntityRowMapper.INSTANCE, params.toArray());
    }

    private AuthUserEntity createOnlyAuthUser(AuthUserEntity user) {
        String sql = "INSERT INTO \"user\" " +
            "(username, password, enabled, account_non_expired, account_non_locked, credentials_non_expired) " +
            "VALUES (?, ?, ?, ?, ?, ?) RETURNING *";
        return authTemplate.queryForObject(
            sql,
            AuthUserEntityRowMapper.INSTANCE,
            user.getUsername(),
            pe.encode(user.getPassword()),
            user.getEnabled(),
            user.getAccountNonExpired(),
            user.getAccountNonLocked(),
            user.getCredentialsNonExpired()
        );
    }

    @Override
    public void deleteInAuthById(UUID id) {
        xaTxTemplate.execute(() -> {
            authTemplate.update("DELETE FROM authority WHERE user_id = ?", id);
            authTemplate.update("DELETE FROM \"user\" WHERE id = ?", id);
            return null;
        });
    }

    @Override
    public UserdataUserEntity createInUserdata(UserdataUserEntity user) {
        String sql = "INSERT INTO \"user\" (username, firstname, lastname, avatar, country_code) VALUES (?, ?, ?, ?, ?) RETURNING *";
        return userdataTemplate.queryForObject(
            sql,
            UserdataUserEntityRowMapper.INSTANCE,
            user.getUsername(),
            user.getFirstname(),
            user.getLastname(),
            user.getAvatar(),
            user.getCountryCode()
        );
    }

    @Override
    public void deleteUser(UUID userdataUserId) {
        String username = findUserdataById(userdataUserId).getUsername();
        deleteInAuthByUsername(username);
        deleteInUserdataById(userdataUserId);
    }

    @Override
    public void deleteInAuthByUsername(String username) {
        UUID userId = authTemplate.queryForObject("SELECT id FROM \"user\" WHERE username = ?", UUID.class, username);
        deleteInAuthById(userId);
    }

    @Override
    public void deleteInUserdataByUsername(String username) {
        UserdataUserEntity user = findRequiredByUsername(username);
        deleteInUserdataById(user.getId());
    }

    @Override
    public void deleteInUserdataById(UUID id) {
        xaTxTemplate.execute(() -> {
            userdataTemplate.update("DELETE FROM friendship WHERE addressee_id = ?", id);
            userdataTemplate.update("DELETE FROM friendship WHERE requester_id = ?", id);
            userdataTemplate.update("DELETE FROM \"user\" WHERE id = ?", id);
            return null;
        });
    }

    @Override
    public UserdataUserEntity findUserdataById(UUID id) {
        String sql = "SELECT * FROM \"user\" WHERE id = ?";
        return userdataTemplate.queryForObject(sql, UserdataUserEntityRowMapper.INSTANCE, id);
    }

    @Override
    public UserdataUserEntity findRequiredByUsername(String username) {
        String sql = "SELECT * FROM \"user\" WHERE username = ?";
        return userdataTemplate.queryForObject(sql, UserdataUserEntityRowMapper.INSTANCE, username);
    }

    @Override
    public void createFriendship(UUID requesterId, UUID addresseeId, LocalDateTime createdDate, FriendshipStatus friendshipStatus) {
        userdataTemplate.update("INSERT INTO friendship "
            + "(requester_id, addressee_id, created_date, status) "
            + "VALUES(?, ?, ?, ?)", requesterId, addresseeId, createdDate, friendshipStatus.name()
        );
    }

    @Override
    public Optional<FriendshipEntity> findFriendshipByRequesterIdAndAddresseeId(UUID requesterId, UUID addresseeId) {
        return userdataTemplate.query(
                "SELECT * FROM friendship WHERE requester_id = ? AND addressee_id = ?",
                FriendshipEntityRowMapper.INSTANCE,
                requesterId,
                addresseeId
            )
            .stream()
            .findFirst();
    }
}

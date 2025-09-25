package guru.qa.rangiffler.tests.e2e.testdata;

import guru.qa.rangiffler.grpc.userdata.FriendStatus;
import guru.qa.rangiffler.tests.e2e.db.entity.auth.AuthUserEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.auth.Authority;
import guru.qa.rangiffler.tests.e2e.db.entity.auth.AuthorityEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.userdata.UserdataUserEntity;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.annotation.Nonnull;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Data
@Accessors(chain = true)
public class TestUser {

    private UUID id;
    private String username;
    private String firstname;
    private String lastname;
    private byte[] avatar;
    private TestCountry country;

    private String password;
    private FriendStatus friendStatus;
    private String countryCode;
    private List<TestUser> friends = new ArrayList<>();
    private List<TestUser> incomeInvitations = new ArrayList<>();
    private List<TestUser> outcomeInvitations = new ArrayList<>();
    private List<TestUser> allPeople = new ArrayList<>();
    private List<TestPhoto> photos = new ArrayList<>();

    private AuthUserEntity authUserEntity;

    public String getIdToStr() {
        return id.toString();
    }

    public TestUser setAvatar(String avatar) {
        this.avatar = avatar.getBytes(StandardCharsets.UTF_8);
        return this;
    }

    public TestUser setAvatar(byte[] avatar) {
        this.avatar = avatar;
        return this;
    }

    public @Nonnull UserdataUserEntity getUserdataUser() {
        UserdataUserEntity userdataUserEntity = new UserdataUserEntity();
        userdataUserEntity.setUsername(username);
        userdataUserEntity.setLastname(lastname);
        userdataUserEntity.setFirstname(firstname);
        userdataUserEntity.setCountryCode(countryCode);
        userdataUserEntity.setAvatar(avatar);
        return userdataUserEntity;
    }

    public @Nonnull AuthUserEntity getDefaultAuthUser() {
        AuthUserEntity authUser = new AuthUserEntity();
        authUser.setUsername(username);
        authUser.setPassword(password);
        authUser.setEnabled(true);
        authUser.setAccountNonExpired(true);
        authUser.setAccountNonLocked(true);
        authUser.setCredentialsNonExpired(true);
        List<AuthorityEntity> authorities = Arrays.stream(Authority.values()).map(
            a -> {
                AuthorityEntity ae = new AuthorityEntity();
                ae.setAuthority(a);
                return ae;
            }
        ).toList();
        authUser.setAuthorities(authorities);
        return authUser;
    }
}

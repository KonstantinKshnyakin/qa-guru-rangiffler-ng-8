package guru.qa.rangiffler.gateway.mapper;

import guru.qa.rangiffler.gateway.model.GqlCountry;
import guru.qa.rangiffler.gateway.model.GqlFriendStatus;
import guru.qa.rangiffler.gateway.model.GqlUser;
import guru.qa.rangiffler.grpc.userdata.User;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.annotation.Nonnull;
import java.nio.charset.StandardCharsets;

import static guru.qa.rangiffler.grpc.userdata.FriendStatus.FS_UNSPECIFIED;
import static guru.qa.rangiffler.grpc.userdata.FriendStatus.NOT_FRIEND;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserMapper {

    public static @Nonnull GqlUser fromGrpcMessage(@Nonnull User userMessage) {
        String avatar = new String(userMessage.getAvatar().toByteArray(), StandardCharsets.UTF_8);
        GqlFriendStatus friendStatus = (userMessage.getFriendStatus() == FS_UNSPECIFIED || userMessage.getFriendStatus() == NOT_FRIEND)
            ? null
            : GqlFriendStatus.valueOf(userMessage.getFriendStatus().name());

        return new GqlUser(
            userMessage.getId(),
            userMessage.getUsername(),
            userMessage.getFirstname(),
            userMessage.getLastname(),
            avatar,
            friendStatus,
            null,
            null,
            null,
            new GqlCountry(userMessage.getCountryCode(), null, null)
        );
    }
}

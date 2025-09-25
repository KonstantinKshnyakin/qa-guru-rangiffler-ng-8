package guru.qa.rangiffler.userdata.mapper;

import com.google.protobuf.ByteString;
import guru.qa.rangiffler.grpc.userdata.FriendStatus;
import guru.qa.rangiffler.grpc.userdata.User;
import guru.qa.rangiffler.userdata.data.UserEntity;
import lombok.experimental.UtilityClass;

@UtilityClass
public class UserEntityMapper {

    public static User toMessage(UserEntity entity) {
        return createUserBuilder(entity).build();
    }

    public static User toMessage(UserEntity entity, FriendStatus friendStatus) {
        return createUserBuilder(entity).setFriendStatus(friendStatus).build();
    }

    private static User.Builder createUserBuilder(UserEntity entity) {
        return User.newBuilder()
            .setId(entity.getId().toString())
            .setUsername(entity.getUsername())
            .setFirstname(entity.getFirstname() != null ? entity.getFirstname() : "")
            .setLastname(entity.getLastname() != null ? entity.getLastname() : "")
            .setAvatar(ByteString.copyFrom(entity.getAvatar() != null ? entity.getAvatar() : new byte[]{}))
            .setCountryCode(entity.getCountryCode());
    }
}

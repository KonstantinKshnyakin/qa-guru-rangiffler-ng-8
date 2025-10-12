package guru.qa.rangiffler.tests.e2e.mapper;

import com.google.protobuf.ByteString;
import guru.qa.rangiffler.grpc.userdata.FriendStatus;
import guru.qa.rangiffler.grpc.userdata.User;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import lombok.experimental.UtilityClass;

@UtilityClass
public class UserMapper {

  public static User toMessage(TestUser testUser, FriendStatus friendStatus) {
    return User.newBuilder()
        .setId(testUser.getId().toString())
        .setUsername(testUser.getUsername())
        .setFirstname(testUser.getFirstname())
        .setLastname(testUser.getLastname())
        .setAvatar(ByteString.copyFrom(testUser.getAvatar() != null ? testUser.getAvatar() : new byte[]{}))
        .setCountryCode(testUser.getCountry().getCode())
        .setFriendStatus(friendStatus)
        .build();
  }
}

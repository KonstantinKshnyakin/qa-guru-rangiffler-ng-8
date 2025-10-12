package guru.qa.rangiffler.gateway.mapper;

import guru.qa.rangiffler.gateway.model.GqlLike;
import guru.qa.rangiffler.gateway.model.GqlLikes;
import guru.qa.rangiffler.grpc.photo.Like;
import guru.qa.rangiffler.grpc.photo.Likes;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LikeMapper {

    public static GqlLikes fromGrpcMessage(Likes likesMessage) {
        return new GqlLikes(
            likesMessage.getTotal(),
            likesMessage.getLikesList().stream().map(LikeMapper::fromGrpcMessage).toList()
        );
    }

    public static GqlLike fromGrpcMessage(Like likeMessage) {
        UUID userId = UUID.fromString(likeMessage.getUserId());
        return new GqlLike(
            userId,
            likeMessage.getUserId(),
            LocalDate.ofInstant(Instant.ofEpochSecond(likeMessage.getCreationDate().getSeconds()), ZoneId.of("UTC"))
        );
    }
}

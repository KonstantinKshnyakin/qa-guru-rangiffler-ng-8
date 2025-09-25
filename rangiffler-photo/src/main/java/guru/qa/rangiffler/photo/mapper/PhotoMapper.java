package guru.qa.rangiffler.photo.mapper;

import com.google.protobuf.ByteString;
import com.google.protobuf.Timestamp;
import guru.qa.rangiffler.grpc.photo.Like;
import guru.qa.rangiffler.grpc.photo.Likes;
import guru.qa.rangiffler.grpc.photo.Photo;
import guru.qa.rangiffler.photo.data.LikeEntity;
import guru.qa.rangiffler.photo.data.PhotoEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PhotoMapper {

    public static Photo toMessage(PhotoEntity photoEntity) {
        return Photo.newBuilder()
            .setId(photoEntity.getId().toString())
            .setSrc(ByteString.copyFrom(Optional.ofNullable(photoEntity.getPhoto()).orElse(new byte[]{})))
            .setCountryCode(photoEntity.getCountryCode())
            .setDescription(photoEntity.getDescription() != null ? photoEntity.getDescription() : "")
            .setCreationDate(toTimestamp(photoEntity.getCreatedDate().toLocalDateTime()))
            .setLikes(
                Likes.newBuilder()
                    .setTotal(photoEntity.getLikes().size())
                    .addAllLikes(
                        photoEntity.getLikes().stream().map(PhotoMapper::toLikeMessage).toList()
                    )
            )
            .build();
    }

    private static Timestamp toTimestamp(LocalDateTime dateTime) {
        return Timestamp.newBuilder()
            .setSeconds(dateTime.toInstant(ZoneOffset.UTC).getEpochSecond())
            .setNanos(dateTime.toInstant(ZoneOffset.UTC).getNano())
            .build();
    }

    private static Like toLikeMessage(LikeEntity likeEntity) {
        return Like.newBuilder()
            .setPhotoId(likeEntity.getId().getPhotoId().toString())
            .setUserId(likeEntity.getId().getUserId().toString())
            .setCreationDate(toTimestamp(likeEntity.getCreatedDate().toLocalDateTime()))
            .build();
    }
}

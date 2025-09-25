package guru.qa.rangiffler.gateway.mapper;

import guru.qa.rangiffler.gateway.model.GqlCountry;
import guru.qa.rangiffler.gateway.model.GqlLikes;
import guru.qa.rangiffler.gateway.model.GqlPhoto;
import guru.qa.rangiffler.grpc.photo.Photo;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.annotation.Nonnull;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PhotoMapper {

    public static @Nonnull GqlPhoto fromGrpcMessage(@Nonnull Photo photoMessage) {
        UUID photoId = UUID.fromString(photoMessage.getId());
        String src = new String(photoMessage.getSrc().toByteArray(), StandardCharsets.UTF_8);

        GqlCountry country = new GqlCountry(photoMessage.getCountryCode(), null, null);

        LocalDate creationDate = LocalDate.ofInstant(
            Instant.ofEpochSecond(photoMessage.getCreationDate().getSeconds()),
            ZoneId.of("UTC")
        );

        GqlLikes likes = LikeMapper.fromGrpcMessage(photoMessage.getLikes());

        return new GqlPhoto(photoId, src, country, photoMessage.getDescription(), creationDate, likes);
    }
}

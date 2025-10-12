package guru.qa.rangiffler.tests.e2e.mapper;

import com.google.protobuf.ByteString;
import com.google.protobuf.Timestamp;
import guru.qa.rangiffler.grpc.photo.Likes;
import guru.qa.rangiffler.grpc.photo.Photo;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.PhotoEntity;
import guru.qa.rangiffler.tests.e2e.testdata.TestCountry;
import guru.qa.rangiffler.tests.e2e.testdata.TestPhoto;
import lombok.experimental.UtilityClass;

import java.util.Collections;

import static java.time.ZoneOffset.UTC;

@UtilityClass
public class PhotoMapper {

  public static TestPhoto toTestPhoto(PhotoEntity photoEntity) {
    return TestPhoto.builder()
        .id(photoEntity.getId())
        .userId(photoEntity.getUserId())
        .photo(photoEntity.getPhoto())
        .country(new TestCountry(photoEntity.getCountryCode(), null, null))
        .description(photoEntity.getDescription() != null ? photoEntity.getDescription() : "")
        .createdDate(photoEntity.getCreatedDate().toLocalDateTime())
        .likes(Collections.emptyList())
        .build();
  }

  public static Photo toMessage(TestPhoto photo) {
    return Photo.newBuilder()
        .setId(photo.getId().toString())
        .setSrc(ByteString.copyFrom(photo.getPhoto() != null ? photo.getPhoto() : new byte[]{}))
        .setCountryCode(photo.getCountryCode())
        .setDescription(photo.getDescription() != null ? photo.getDescription() : "")
        .setCreationDate(Timestamp.newBuilder()
            .setSeconds(photo.getCreatedDate().toInstant(UTC).getEpochSecond())
            .setNanos(photo.getCreatedDate().toInstant(UTC).getNano())
        )
        .setLikes(Likes.newBuilder().build())
        .build();
  }
}

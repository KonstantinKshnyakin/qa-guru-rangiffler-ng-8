package guru.qa.rangiffler.tests.e2e.db.repository;


import guru.qa.rangiffler.tests.e2e.db.entity.photo.LikeEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.PhotoEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.StatisticEntity;
import guru.qa.rangiffler.tests.e2e.testdata.TestPhoto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PhotoRepository {

    TestPhoto createPhoto(UUID userId, String countryCode, byte[] image, String description);

  PhotoEntity createPhoto(PhotoEntity photo);

  void deletePhoto(UUID id);

  PhotoEntity findRequiredPhotoById(UUID photoId);

  Optional<PhotoEntity> findPhotoById(UUID photoId);

  default Optional<PhotoEntity> findPhotoById(String photoId) {
    return findPhotoById(UUID.fromString(photoId));
  }

  List<PhotoEntity> findByUserId(UUID userId);

  Optional<StatisticEntity> findStatisticByUserIdAndCountryId(UUID userId, String countryCode);

  void updateStatisticByUserIdAndCountryId(UUID userId, String countryCode, Integer count);

  void createStatisticByUserIdAndCountryId(UUID userId, String countryCode, Integer count);

  void deleteStatisticByUserIdAndCountryId(UUID userId, String countryCode);

  void likePhoto(UUID userId, UUID photoId, LocalDate createdDate);

  List<LikeEntity> findLikesByPhotoId(UUID photoId);

  default List<LikeEntity> findLikesByPhotoId(String photoId) {
    return findLikesByPhotoId(UUID.fromString(photoId));
  }
}

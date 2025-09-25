package guru.qa.rangiffler.photo.service;

import guru.qa.rangiffler.grpc.photo.*;
import guru.qa.rangiffler.photo.data.LikeEntity;
import guru.qa.rangiffler.photo.data.LikeId;
import guru.qa.rangiffler.photo.data.PhotoEntity;
import guru.qa.rangiffler.photo.data.repository.PhotoRepository;
import guru.qa.rangiffler.photo.exception.IllegalPhotoAccessException;
import guru.qa.rangiffler.photo.exception.PhotoNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class PhotoService {

    private final PhotoRepository photoRepository;
    private final StatisticService statisticService;

    public Page<PhotoEntity> getPhotos(PhotoRequest request) {
        return photoRepository.findByUserIdIn(
            request.getUserIdsList().stream().map(UUID::fromString).toList(),
            PageRequest.of(request.getPage(), request.getSize())
        );
    }

    @Transactional
    public PhotoEntity createPhoto(CreatePhotoRequest request) {
        PhotoEntity photoEntity = new PhotoEntity();

        photoEntity.setUserId(UUID.fromString(request.getUserId()));
        photoEntity.setPhoto(request.getSrc().toByteArray());
        photoEntity.setCountryCode(request.getCountryCode());
        photoEntity.setDescription(request.getDescription());
        photoEntity.setCreatedDate(Timestamp.from(Instant.now()));

        photoRepository.save(photoEntity);
        statisticService.increment(photoEntity.getUserId(), photoEntity.getCountryCode());
        return photoEntity;
    }

    @Transactional
    public PhotoEntity updatePhoto(UpdatePhotoRequest request) {
        PhotoEntity photoEntity = findPhotoOrThrow(request.getId());
        String originalCountryCode = photoEntity.getCountryCode();

        if (!photoEntity.getUserId().equals(UUID.fromString(request.getUserId()))) {
            throw new IllegalPhotoAccessException(photoEntity.getId().toString(), request.getUserId());
        }

        photoEntity.setCountryCode(request.getCountryCode());
        photoEntity.setDescription(request.getDescription());
        photoEntity.setPhoto(request.getSrc().toByteArray());

        photoRepository.save(photoEntity);
        if (!originalCountryCode.equals(photoEntity.getCountryCode())) {
            statisticService.move(photoEntity.getUserId(), originalCountryCode, photoEntity.getCountryCode());
        }
        return photoEntity;
    }

    public PhotoEntity likePhoto(LikePhotoRequest request) {
        PhotoEntity photoEntity = findPhotoOrThrow(request.getPhotoId());

        UUID userId = UUID.fromString(request.getUserId());
        UUID photoId = UUID.fromString(request.getPhotoId());
        Optional<LikeEntity> likeOpt = photoEntity.getLikes().stream()
            .filter(like -> {
                LikeId id = like.getId();
                return id.getUserId().equals(userId)
                    && id.getPhotoId().equals(photoId);
            }).findFirst();

        if (likeOpt.isEmpty()) {
            LikeEntity likeEntity = LikeEntity.of(userId, photoId);
            photoEntity.getLikes().add(likeEntity);
        } else {
            photoEntity.getLikes().remove(likeOpt.get());
        }
        photoRepository.save(photoEntity);
        return photoEntity;
    }

    @Transactional
    public void deletePhoto(DeletePhotoRequest request) {
        PhotoEntity photoEntity = findPhotoOrThrow(request.getPhotoId());

        if (!photoEntity.getUserId().equals(UUID.fromString(request.getUserId()))) {
            throw new IllegalPhotoAccessException(photoEntity.getId().toString(), request.getUserId());
        }

        photoRepository.delete(photoEntity);
        statisticService.decrement(photoEntity.getUserId(), photoEntity.getCountryCode());
    }

    public PhotoEntity findPhotoOrThrow(String photoId) {
        return photoRepository.findById(UUID.fromString(photoId))
            .orElseThrow(() -> new PhotoNotFoundException(photoId));
    }
}

package guru.qa.rangiffler.tests.e2e.db.repository.impl;


import guru.qa.rangiffler.tests.e2e.db.entity.photo.LikeEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.PhotoEntity;
import guru.qa.rangiffler.tests.e2e.db.entity.photo.StatisticEntity;
import guru.qa.rangiffler.tests.e2e.db.mapper.PhotoEntityRowMapper;
import guru.qa.rangiffler.tests.e2e.db.mapper.StatisticEntityRowMapper;
import guru.qa.rangiffler.tests.e2e.db.repository.PhotoRepository;
import guru.qa.rangiffler.tests.e2e.db.tpl.DataSources;
import guru.qa.rangiffler.tests.e2e.db.tpl.XaTransactionTemplate;
import guru.qa.rangiffler.tests.e2e.mapper.PhotoMapper;
import guru.qa.rangiffler.tests.e2e.testdata.TestPhoto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

public class PhotoRepositoryJdbc implements PhotoRepository {

    private final JdbcTemplate photoTemplate = new JdbcTemplate(DataSources.dataSource(CFG.photoJdbcUrl()));
    private final XaTransactionTemplate photoTxt = new XaTransactionTemplate(CFG.authJdbcUrl(), CFG.userdataJdbcUrl());

    @Override
    public TestPhoto createPhoto(UUID userId, String countryCode, byte[] image, String description) {
        PhotoEntity photoEntity = new PhotoEntity();
        photoEntity.setUserId(userId);
        photoEntity.setCountryCode(countryCode);
        photoEntity.setDescription(description);
        photoEntity.setPhoto(image);
        photoEntity.setCreatedDate(Timestamp.from(Instant.now()));
        photoEntity = createPhoto(photoEntity);
        return PhotoMapper.toTestPhoto(photoEntity);
    }

    @Override
    public PhotoEntity createPhoto(PhotoEntity photo) {
        String sql = "INSERT INTO photo "
            + "(user_id, country_code, description, photo, created_date) "
            + "VALUES(?, ?, ?, ?, ?) RETURNING *";
        UUID userId = photo.getUserId();
        String countryCode = photo.getCountryCode();
        return photoTxt.execute(() -> {
            PhotoEntity savedPhoto = photoTemplate.queryForObject(
                sql,
                PhotoEntityRowMapper.INSTANCE,
                userId,
                countryCode,
                photo.getDescription(),
                photo.getPhoto(),
                photo.getCreatedDate()
            );

            Optional<StatisticEntity> statistic = findStatisticByUserIdAndCountryId(userId, countryCode);
            if (statistic.isPresent()) {
                updateStatisticByUserIdAndCountryId(userId, countryCode, statistic.get().getCount() + 1);
            } else {
                createStatisticByUserIdAndCountryId(userId, countryCode, 1);
            }

            return savedPhoto;
        });
    }

    @Override
    public void deletePhoto(UUID photoId) {
        Optional<PhotoEntity> optionalPhoto = findPhotoById(photoId);
        optionalPhoto.ifPresent(photoEntity -> photoTxt.execute(() -> {
            StatisticEntity statistic = findStatisticByUserIdAndCountryId(photoEntity.getUserId(),
                    photoEntity.getCountryCode()).orElseThrow();

                if (statistic.getCount() - 1 == 0) {
                    deleteStatisticByUserIdAndCountryId(photoEntity.getUserId(), photoEntity.getCountryCode());
                } else {
                    updateStatisticByUserIdAndCountryId(photoEntity.getUserId(), photoEntity.getCountryCode(),
                        statistic.getCount() - 1);
                }

                deleteLikesByPhotoId(photoId);
                photoTemplate.update("DELETE FROM \"photo\" WHERE id = ?", photoId);
                return null;
            })
        );
    }

    @Override
    public PhotoEntity findRequiredPhotoById(UUID photoId) {
        return photoTemplate.queryForObject("SELECT * FROM \"photo\" WHERE id = ?", PhotoEntityRowMapper.INSTANCE, photoId);
    }

    @Override
    public Optional<PhotoEntity> findPhotoById(UUID photoId) {
        return
            photoTemplate.query("SELECT * FROM \"photo\" WHERE id = ?", PhotoEntityRowMapper.INSTANCE, photoId)
                .stream()
                .findFirst();
    }

    @Override
    public List<PhotoEntity> findByUserId(UUID userId) {
        return photoTemplate.query("SELECT * FROM \"photo\" WHERE user_id = ?", PhotoEntityRowMapper.INSTANCE, userId);
    }

    @Override
    public Optional<StatisticEntity> findStatisticByUserIdAndCountryId(UUID userId, String countryCode) {
        String sql = "SELECT * FROM \"statistic\" WHERE user_id = ? and country_code = ?";
        return photoTemplate.query(
                sql,
                StatisticEntityRowMapper.INSTANCE,
                userId,
                countryCode
            )
            .stream()
            .findFirst();
    }

    @Override
    public void updateStatisticByUserIdAndCountryId(UUID userId, String countryCode, Integer count) {
        photoTemplate.update("UPDATE \"statistic\" SET count = ? WHERE user_id = ? and country_code = ?",
            count, userId, countryCode);
    }

    @Override
    public void createStatisticByUserIdAndCountryId(UUID userId, String countryCode, Integer count) {
        photoTemplate.update("INSERT INTO \"statistic\" (user_id, country_code, count) VALUES(?, ?, ?)",
            userId, countryCode, count);
    }

    @Override
    public void deleteStatisticByUserIdAndCountryId(UUID userId, String countryCode) {
        photoTemplate.update("DELETE FROM \"statistic\" WHERE user_id = ? and country_code = ?", userId, countryCode);
    }

    @Override
    public void likePhoto(UUID userId, UUID photoId, LocalDate createdDate) {
        photoTxt.execute(() -> {
            KeyHolder kh = new GeneratedKeyHolder();
            photoTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO \"like\" (user_id, photo_id, created_date) VALUES(?, ?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS
                );
                ps.setObject(1, userId);
                ps.setObject(2, photoId);
                ps.setDate(3, Date.valueOf(createdDate));
                return ps;
            }, kh);
            return null;
        });
    }

    @Override
    public List<LikeEntity> findLikesByPhotoId(UUID photoId) {
        return photoTemplate.query(
            "SELECT * FROM \"like\"  WHERE photo_id = ?",
            (ResultSet rs, int rowNum) -> {
                LikeEntity likeEntity = new LikeEntity();
                likeEntity.setUserId(rs.getObject("user_id", UUID.class));
                likeEntity.setUserId(rs.getObject("photo_id", UUID.class));
                likeEntity.setCreatedDate(rs.getTimestamp("created_date"));
                return likeEntity;
            },
            photoId
        );
    }

    public void deleteLikesByPhotoId(UUID photoId) {
        photoTemplate.update("DELETE FROM \"like\" WHERE photo_id = ?", photoId);
    }
}

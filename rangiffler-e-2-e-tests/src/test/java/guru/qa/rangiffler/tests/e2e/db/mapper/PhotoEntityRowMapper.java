package guru.qa.rangiffler.tests.e2e.db.mapper;


import guru.qa.rangiffler.tests.e2e.db.entity.photo.PhotoEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PhotoEntityRowMapper implements RowMapper<PhotoEntity> {

    public static final PhotoEntityRowMapper INSTANCE = new PhotoEntityRowMapper();

    @Override
    public PhotoEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        PhotoEntity photoEntity = new PhotoEntity();
        photoEntity.setId(rs.getObject("id", UUID.class));
        photoEntity.setUserId(rs.getObject("user_id", UUID.class));
        photoEntity.setCountryCode(rs.getString("country_code"));
        photoEntity.setDescription(rs.getString("description"));
        photoEntity.setPhoto(rs.getBytes("photo"));
        photoEntity.setCreatedDate(rs.getTimestamp("created_date"));
        return photoEntity;
    }
}

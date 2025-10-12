package guru.qa.rangiffler.tests.e2e.db.mapper;


import guru.qa.rangiffler.tests.e2e.db.entity.country.CountryEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CountryEntityRowMapper implements RowMapper<CountryEntity> {

    public static final CountryEntityRowMapper INSTANCE = new CountryEntityRowMapper();

  @Override
  public CountryEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
      CountryEntity countryEntity = new CountryEntity();
    countryEntity.setCode(rs.getString("code"));
    countryEntity.setName(rs.getString("name"));
    countryEntity.setFlag(rs.getBytes("flag"));
    return countryEntity;
  }
}

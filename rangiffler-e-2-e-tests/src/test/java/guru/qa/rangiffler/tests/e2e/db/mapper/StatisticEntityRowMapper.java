package guru.qa.rangiffler.tests.e2e.db.mapper;

import guru.qa.rangiffler.tests.e2e.db.entity.photo.StatisticEntity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StatisticEntityRowMapper implements RowMapper<StatisticEntity> {

    public static final StatisticEntityRowMapper INSTANCE = new StatisticEntityRowMapper();

    @Override
    public StatisticEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        StatisticEntity statisticEntity = new StatisticEntity();
        statisticEntity.setUserId(rs.getObject("user_id", UUID.class));
        statisticEntity.setCountryCode(rs.getString("country_code"));
        statisticEntity.setCount(rs.getInt("count"));
        return statisticEntity;
    }
}

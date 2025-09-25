package guru.qa.rangiffler.tests.e2e.db.repository.impl;


import guru.qa.rangiffler.tests.e2e.db.entity.country.CountryEntity;
import guru.qa.rangiffler.tests.e2e.db.mapper.CountryEntityRowMapper;
import guru.qa.rangiffler.tests.e2e.db.repository.CountryRepository;
import guru.qa.rangiffler.tests.e2e.db.tpl.DataSources;
import org.springframework.jdbc.core.JdbcTemplate;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

public class CountryRepositoryJdbc implements CountryRepository {

    protected final JdbcTemplate jdbcTemplate = new JdbcTemplate(DataSources.dataSource(CFG.countryJdbcUrl()));

    @Override
    public CountryEntity findCountryByCode(String code) {
        return jdbcTemplate.queryForObject(
            "SELECT * FROM country WHERE code = ?",
            CountryEntityRowMapper.INSTANCE,
            code
        );
    }
}

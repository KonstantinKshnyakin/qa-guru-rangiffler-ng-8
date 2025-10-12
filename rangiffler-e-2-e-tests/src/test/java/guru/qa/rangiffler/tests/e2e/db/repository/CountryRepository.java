package guru.qa.rangiffler.tests.e2e.db.repository;


import guru.qa.rangiffler.tests.e2e.db.entity.country.CountryEntity;

public interface CountryRepository {

    CountryEntity findCountryByCode(String code);
}

package guru.qa.rangiffler.tests.e2e.mapper;

import guru.qa.rangiffler.tests.e2e.db.entity.country.CountryEntity;
import guru.qa.rangiffler.tests.e2e.testdata.TestCountry;
import lombok.experimental.UtilityClass;

@UtilityClass
public class CountryMapper {

  public static TestCountry toTestCountry(CountryEntity countryEntity) {
    return new TestCountry(
        countryEntity.getCode(),
        countryEntity.getName(),
        countryEntity.getFlag()
    );
  }
}

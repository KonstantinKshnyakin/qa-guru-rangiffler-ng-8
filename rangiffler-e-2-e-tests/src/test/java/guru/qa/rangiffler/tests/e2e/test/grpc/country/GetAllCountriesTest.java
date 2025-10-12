package guru.qa.rangiffler.tests.e2e.test.grpc.country;


import com.google.protobuf.Empty;
import guru.qa.rangiffler.grpc.country.AllCountriesResponse;
import guru.qa.rangiffler.grpc.country.Country;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagCountryService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

@TagCountryService
@FeatureTravel
@DisplayName("[GRPC] Country.getAllCountries")
class GetAllCountriesTest extends CountryTestBase {

    @Test
    @DisplayName("[GRPC] Проверка получения списка всех стран")
    void shouldAllCountriesTest() {
        AllCountriesResponse response = COUNTRY_SERVICE_STUB.getAllCountries(Empty.getDefaultInstance());

        List<Country> countries = response.getAllCountriesList();
        Assertions.assertFalse(countries.isEmpty(), "Country list is empty");
        countries.forEach(country ->
            Assertions.assertAll(
                () -> Assertions.assertNotNull(country.getFlag(), "Flag is missing for country: " + country.getName()),
                () -> Assertions.assertNotNull(country.getCode(), "Code is missing for country: " + country.getName()),
                () -> Assertions.assertNotNull(country.getName(), "Name is missing for country: " + country.getCode())
            )
        );
    }
}

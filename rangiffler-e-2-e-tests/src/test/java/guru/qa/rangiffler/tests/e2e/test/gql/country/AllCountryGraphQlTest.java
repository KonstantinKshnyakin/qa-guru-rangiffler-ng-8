package guru.qa.rangiffler.tests.e2e.test.gql.country;

import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.test.gql.BaseGraphQlTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rangiffler.GetCountriesQuery;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

@FeatureTravel
@DisplayName("[GraphQL] countries")
public class AllCountryGraphQlTest extends BaseGraphQlTest {

    @TUser
    @Test
    @DisplayName("[GraphQL] Проверка получения списка всех стран")
    void shouldAllCountriesQueryShouldReturnValidCountriesTest() {
        GetCountriesQuery.Data data = executeSuccessQuery(new GetCountriesQuery());

        List<GetCountriesQuery.Country> countries = data.countries;
        assertFalse(countries.isEmpty(), "Countries list should not be empty");
        for (GetCountriesQuery.Country country : countries) {
            assertFalse(country.code.isEmpty(), "Country code should not be empty");
            assertFalse(country.name.isEmpty(), "Country name should not be empty");
            assertFalse(country.flag.isBlank(), "Country flag should match the expected format");
        }
    }
}
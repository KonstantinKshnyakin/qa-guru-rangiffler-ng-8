package guru.qa.rangiffler.tests.e2e.test.grpc.country;


import guru.qa.rangiffler.grpc.country.Country;
import guru.qa.rangiffler.grpc.country.GetCountryByCodeRequest;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.FeatureTravel;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.label.TagCountryService;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import io.grpc.Status;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static guru.qa.rangiffler.tests.e2e.testdata.Countries.US;

@TagCountryService
@FeatureTravel
@DisplayName("[GRPC] Country.getCountryByCode")
class GetCountryTest extends CountryTestBase {

    @Test
    @DisplayName("[GRPC] Проверка получения страны по коду")
    void shouldGetCountryByCodeTest() {
        Countries us = US;
        Country response = COUNTRY_SERVICE_STUB.getCountryByCode(
                GetCountryByCodeRequest.newBuilder()
                    .setCode(us.getCode())
                        .build()
        );

        Assertions.assertEquals(us.getCode(), response.getCode(), "Country code is incorrect");
        Assertions.assertEquals(us.getName(), response.getName(), "Country name is incorrect");
        Assertions.assertFalse(response.getFlag().isEmpty(), "Flag is empty");
    }

    @Test
    @DisplayName("Проверка получения страны по пустому коду")
    void shouldGetCountryByCodeNotFoundTest() {
        GetCountryByCodeRequest request = GetCountryByCodeRequest.newBuilder()
            .setCode("")
            .build();

        assertGrpcException(() -> COUNTRY_SERVICE_STUB.getCountryByCode(request), Status.Code.NOT_FOUND);
    }


    @Test
    @DisplayName("Проверка получения страны по пробельному коду")
    void shouldGetCountryByCodeNotFoundSpaceTest() {
        GetCountryByCodeRequest request = GetCountryByCodeRequest.newBuilder()
            .setCode(" ")
            .build();

        assertGrpcException(() -> COUNTRY_SERVICE_STUB.getCountryByCode(request), Status.Code.NOT_FOUND);
    }


    @Test
    @DisplayName("Проверка получения страны по несуществующему коду")
    void getCountryByCodeNotFound111111Test() {
        GetCountryByCodeRequest request = GetCountryByCodeRequest.newBuilder()
            .setCode("11111111")
            .build();

        assertGrpcException(() -> COUNTRY_SERVICE_STUB.getCountryByCode(request), Status.Code.NOT_FOUND);
    }
}

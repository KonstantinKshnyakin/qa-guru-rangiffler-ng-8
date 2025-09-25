package guru.qa.rangiffler.gateway.client;

import com.google.protobuf.Empty;
import guru.qa.rangiffler.gateway.mapper.CountryMapper;
import guru.qa.rangiffler.gateway.model.GqlCountry;
import guru.qa.rangiffler.grpc.country.AllCountriesResponse;
import guru.qa.rangiffler.grpc.country.Country;
import guru.qa.rangiffler.grpc.country.CountryServiceGrpc.CountryServiceBlockingStub;
import guru.qa.rangiffler.grpc.country.GetCountryByCodeRequest;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CountryClient {

    @GrpcClient("grpcCountryClient")
    private CountryServiceBlockingStub countryServiceStub;

    public List<GqlCountry> getAllCountries() {
        AllCountriesResponse response = countryServiceStub.getAllCountries(Empty.getDefaultInstance());
        return response.getAllCountriesList()
            .stream()
            .map(CountryMapper::fromGrpcMessage)
            .toList();
    }

    public GqlCountry getCountryByCode(String countryCode) {
        GetCountryByCodeRequest request = GetCountryByCodeRequest.newBuilder().setCode(countryCode).build();
        Country response = countryServiceStub.getCountryByCode(request);
        return CountryMapper.fromGrpcMessage(response);
    }
}

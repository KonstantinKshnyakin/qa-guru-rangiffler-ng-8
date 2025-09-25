package guru.qa.rangiffler.country.service;

import com.google.protobuf.Empty;
import guru.qa.rangiffler.grpc.country.AllCountriesResponse;
import guru.qa.rangiffler.grpc.country.Country;
import guru.qa.rangiffler.grpc.country.CountryServiceGrpc;
import guru.qa.rangiffler.grpc.country.GetCountryByCodeRequest;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import guru.qa.rangiffler.country.data.CountryEntity;
import guru.qa.rangiffler.country.data.repository.CountryRepository;
import guru.qa.rangiffler.country.exception.CountryNotFoundException;
import guru.qa.rangiffler.country.mapper.CountryMapper;

import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@GrpcService
public class CountryService extends CountryServiceGrpc.CountryServiceImplBase {

    private final CountryRepository countryRepository;

    @Override
    public void getAllCountries(Empty request, StreamObserver<AllCountriesResponse> responseObserver) {
        List<Country> countries = countryRepository.findAll().stream()
            .map(CountryMapper::toMessage)
            .toList();
        AllCountriesResponse countriesResponse = AllCountriesResponse.newBuilder()
                .addAllAllCountries(countries)
                    .build();
        responseObserver.onNext(countriesResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void getCountryByCode(GetCountryByCodeRequest request, StreamObserver<Country> responseObserver) {
        CountryEntity countryEntity = countryRepository.findByCode(request.getCode())
            .orElseThrow(() -> new CountryNotFoundException(request.getCode()));

        responseObserver.onNext(CountryMapper.toMessage(countryEntity));
        responseObserver.onCompleted();
    }
}

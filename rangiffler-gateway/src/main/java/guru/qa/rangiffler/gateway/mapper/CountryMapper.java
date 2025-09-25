package guru.qa.rangiffler.gateway.mapper;

import guru.qa.rangiffler.gateway.model.GqlCountry;
import guru.qa.rangiffler.grpc.country.Country;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.annotation.Nonnull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CountryMapper {

    public static @Nonnull GqlCountry fromGrpcMessage(@Nonnull Country countryMessage) {
        return new GqlCountry(
            countryMessage.getCode(),
            countryMessage.getName(),
            countryMessage.getFlag()
        );
    }
}

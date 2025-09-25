package guru.qa.rangiffler.country.mapper;

import guru.qa.rangiffler.country.data.CountryEntity;
import guru.qa.rangiffler.grpc.country.Country;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CountryMapper {

  public static Country toMessage(CountryEntity countryEntity) {
    return Country.newBuilder()
        .setCode(countryEntity.getCode())
        .setName(countryEntity.getName())
        .setFlag(new String(countryEntity.getFlag(), StandardCharsets.UTF_8))
            .build();
  }
}

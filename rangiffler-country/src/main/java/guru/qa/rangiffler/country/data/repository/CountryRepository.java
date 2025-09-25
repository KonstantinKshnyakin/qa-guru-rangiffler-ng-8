package guru.qa.rangiffler.country.data.repository;


import guru.qa.rangiffler.country.data.CountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CountryRepository extends JpaRepository<CountryEntity, String> {

  Optional<CountryEntity> findByCode(String code);
}

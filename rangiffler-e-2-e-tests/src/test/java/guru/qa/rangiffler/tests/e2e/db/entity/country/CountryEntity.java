package guru.qa.rangiffler.tests.e2e.db.entity.country;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CountryEntity {

  private String code;
  private String name;
  private byte[] flag;
}

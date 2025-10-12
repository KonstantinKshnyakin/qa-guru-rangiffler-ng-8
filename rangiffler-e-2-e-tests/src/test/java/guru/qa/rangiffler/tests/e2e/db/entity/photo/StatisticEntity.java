package guru.qa.rangiffler.tests.e2e.db.entity.photo;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class StatisticEntity {

  private UUID userId;
  private String countryCode;
  private Integer count;
}

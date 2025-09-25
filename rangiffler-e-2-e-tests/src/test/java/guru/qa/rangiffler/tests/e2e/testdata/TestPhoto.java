package guru.qa.rangiffler.tests.e2e.testdata;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class TestPhoto {

  private UUID id;
  private UUID userId;
  private TestCountry country;
  private String description;
  private byte[] photo;
  private LocalDateTime createdDate;
  private List<TestLike> likes;

  public String getIdToStr() {
    return id.toString();
  }

  public String getCountryCode() {
    return country.getCode();
  }
}

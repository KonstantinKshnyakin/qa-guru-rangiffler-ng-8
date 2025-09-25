package guru.qa.rangiffler.tests.e2e.db.entity.photo;

import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
public class PhotoEntity {

  private UUID id;
  private UUID userId;
  private String countryCode;
  private String description;
  private byte[] photo;
  private Timestamp createdDate;
}

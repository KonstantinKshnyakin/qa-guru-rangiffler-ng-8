package guru.qa.rangiffler.tests.e2e.db.entity.userdata;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UserdataUserEntity {

  private UUID id;
  private String username;
  private String firstname;
  private String lastname;
  private byte[] avatar;
  private String countryCode;
}

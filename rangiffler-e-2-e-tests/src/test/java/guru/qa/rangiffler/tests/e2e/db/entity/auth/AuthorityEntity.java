package guru.qa.rangiffler.tests.e2e.db.entity.auth;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AuthorityEntity {

  private UUID id;
    private UUID userId;
  private Authority authority;
}

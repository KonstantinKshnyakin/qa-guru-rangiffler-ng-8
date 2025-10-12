package guru.qa.rangiffler.tests.e2e.testdata;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TestLike {

  private UUID userId;
  private LocalDateTime creationDate;
}

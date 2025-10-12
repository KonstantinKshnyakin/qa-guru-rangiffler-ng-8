package guru.qa.rangiffler.tests.e2e.testdata;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "flag")
public class TestCountry {

  private String code;
  private String name;
  private byte[] flag;
}

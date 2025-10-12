package guru.qa.rangiffler.tests.e2e.testdata;

import lombok.Getter;

@Getter
public enum Countries {
  US("us", "United States"),
  CA("ca", "Canada"),
  CN("cn", "China"),
  MX("mx", "Mexico"),
  DE("de", "Germany"),
  RU("ru", "Russian Federation");

  private String code;
  private String name;

  Countries(String code, String name) {
    this.code = code;
    this.name = name;
  }
}

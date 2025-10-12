package guru.qa.rangiffler.country.exception;

import java.util.NoSuchElementException;

public class CountryNotFoundException extends NoSuchElementException {

  public CountryNotFoundException(String countryCode) {
    super("Не найдена страна с кодом: " + countryCode);
  }
}

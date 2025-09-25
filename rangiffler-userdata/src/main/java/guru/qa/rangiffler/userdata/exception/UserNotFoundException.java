package guru.qa.rangiffler.userdata.exception;

import java.util.NoSuchElementException;

public class UserNotFoundException extends NoSuchElementException {

    public UserNotFoundException(String userAttribute) {
        super("Пользователь " + userAttribute + " не найден");
    }
}

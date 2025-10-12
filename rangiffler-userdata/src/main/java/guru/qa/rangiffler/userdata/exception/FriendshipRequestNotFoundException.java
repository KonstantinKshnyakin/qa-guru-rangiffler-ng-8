package guru.qa.rangiffler.userdata.exception;

import java.util.NoSuchElementException;

public class FriendshipRequestNotFoundException extends NoSuchElementException {

    public FriendshipRequestNotFoundException(String requester, String addressee) {
        super("Запрос дружбы от " + requester + " к " + addressee + " не найден");
    }
}

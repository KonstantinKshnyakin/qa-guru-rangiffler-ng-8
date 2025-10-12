package guru.qa.rangiffler.userdata.exception;

import java.util.NoSuchElementException;

public class FriendshipNotFoundException extends NoSuchElementException {

    public FriendshipNotFoundException(String actionAuthorUsername, String actionTargetUserName) {
        super("Дружба между " + actionAuthorUsername + " и " + actionTargetUserName + " не найдена");
    }
}

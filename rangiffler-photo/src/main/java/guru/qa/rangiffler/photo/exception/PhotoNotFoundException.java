package guru.qa.rangiffler.photo.exception;

import java.util.NoSuchElementException;

public class PhotoNotFoundException extends NoSuchElementException {

    private static final String ERROR_MESSAGE = "Фото с идентификатором %s не найдено";

    public PhotoNotFoundException(String photoId) {
        super(String.format(ERROR_MESSAGE, photoId));
    }
}

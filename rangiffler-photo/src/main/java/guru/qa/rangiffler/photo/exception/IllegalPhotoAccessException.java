package guru.qa.rangiffler.photo.exception;

public class IllegalPhotoAccessException extends IllegalStateException {

    private static final String ERROR_MESSAGE = "Фото с идентификатором %s не может быть модифицирован пользователем %s";

    public IllegalPhotoAccessException(String photoId, String userId) {
        super(String.format(ERROR_MESSAGE, photoId, userId));
    }
}

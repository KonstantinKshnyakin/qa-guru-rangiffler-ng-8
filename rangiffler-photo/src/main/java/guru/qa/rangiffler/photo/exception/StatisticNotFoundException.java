package guru.qa.rangiffler.photo.exception;

import java.util.NoSuchElementException;
import java.util.UUID;

public class StatisticNotFoundException extends NoSuchElementException {

    private static final String ERROR_MESSAGE = "Статистика для пользователя %s и идентификатором страны %s не найдена";

    public StatisticNotFoundException(UUID userId, String countryCode) {
        super(String.format(ERROR_MESSAGE, userId, countryCode));
    }
}

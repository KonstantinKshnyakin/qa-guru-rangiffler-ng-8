package guru.qa.rangiffler.tests.e2e.utils;

import lombok.experimental.UtilityClass;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;
import org.junit.jupiter.api.Assertions;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

@UtilityClass
public class AwaitUtil {

    public static <T> T until(
        Callable<T> callable,
        Predicate<T> condition
    ) {
        return Awaitility.await()
            .atMost(Duration.ofSeconds(3))
            .pollInterval(Duration.ofMillis(100))
            .ignoreExceptions()
            .until(callable, condition);
    }


    public static void awaitAndAssert(Callable<Boolean> condition) {
        boolean isSuccess = false;
        try {
            Awaitility.await()
                .atMost(Duration.ofSeconds(3))
                .pollInterval(Duration.ofMillis(100))
                .until(condition);
            isSuccess = true;
        } catch (ConditionTimeoutException e) {
        }
        Assertions.assertTrue(isSuccess);
    }
}

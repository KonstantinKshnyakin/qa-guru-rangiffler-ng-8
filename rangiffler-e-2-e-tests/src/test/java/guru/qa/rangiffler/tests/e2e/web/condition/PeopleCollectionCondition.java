package guru.qa.rangiffler.tests.e2e.web.condition;

import com.codeborne.selenide.CheckResult;
import com.codeborne.selenide.Driver;
import com.codeborne.selenide.WebElementsCondition;
import com.codeborne.selenide.impl.CollectionSource;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import guru.qa.rangiffler.tests.e2e.web.component.UserCard;
import lombok.experimental.UtilityClass;
import org.openqa.selenium.WebElement;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

import static com.codeborne.selenide.Selenide.$;

@UtilityClass
public class PeopleCollectionCondition {

    public static WebElementsCondition containsExactlyPeople(Collection<TestUser> expectedPeople) {
        return new WebElementsCondition() {
            @Nonnull
            @Override
            public CheckResult check(Driver driver, List<WebElement> elements) {
                List<TestUser> actualUsers = elements.stream()
                    .map(e -> new UserCard($(e)).toTestUser())
                    .toList();

                List<TestUser> expectedSorted = expectedPeople.stream()
                    .sorted(Comparator.comparing(TestUser::getUsername))
                    .toList();

                List<TestUser> actualSorted = actualUsers.stream()
                    .sorted(Comparator.comparing(TestUser::getUsername))
                    .toList();

                if (expectedSorted.size() != actualSorted.size()) {
                    return CheckResult.rejected(
                        String.format("Incorrect table size. Expected: %d, actual: %d",
                            expectedSorted.size(), actualSorted.size()),
                        elements
                    );
                }

                for (int i = 0; i < expectedSorted.size(); i++) {
                    if (!equal(expectedSorted.get(i), actualSorted.get(i))) {
                        return CheckResult.rejected(
                            String.format(
                                "User mismatch at index %d. Expected: %s, actual: %s. Full expected list: %s, actual list: %s",
                                i, expectedSorted.get(i), actualSorted.get(i),
                                expectedSorted, actualSorted
                            ),
                            elements
                        );
                    }
                }
                return CheckResult.accepted();
            }

            @Override
            public void fail(CollectionSource collection, CheckResult lastCheckResult,
                             @Nullable Exception cause, long timeoutMs) {
                throw new AssertionError(lastCheckResult.message(), cause);
            }

            @Override
            public String toString() {
                return "PeopleCollectionCondition.containsExactlyPeople(sorted)";
            }
        };
    }

    public static WebElementsCondition containsPeople(Collection<TestUser> expectedPeople) {
        return new WebElementsCondition() {
            @Nonnull
            @Override
            public CheckResult check(Driver driver, List<WebElement> elements) {
                List<TestUser> actualUsers = elements.stream()
                    .map(e -> new UserCard($(e)).toTestUser())
                    .toList();

                List<TestUser> actualSorted = actualUsers.stream()
                    .sorted(Comparator.comparing(TestUser::getUsername))
                    .toList();

                List<TestUser> expectedSorted = expectedPeople.stream()
                    .sorted(Comparator.comparing(TestUser::getUsername))
                    .toList();

                List<TestUser> notFound = new ArrayList<>();
                for (TestUser expected : expectedSorted) {
                    boolean present = actualSorted.stream().anyMatch(a -> equal(expected, a));
                    if (!present) {
                        notFound.add(expected);
                    }
                }

                if (notFound.isEmpty()) {
                    return CheckResult.accepted();
                }

                return CheckResult.rejected(
                    String.format(
                        "Missing expected users: %s. Actual list: %s",
                        notFound, actualSorted
                    ),
                    elements
                );
            }

            @Override
            public void fail(CollectionSource collection, CheckResult lastCheckResult,
                             @Nullable Exception cause, long timeoutMs) {
                throw new AssertionError(lastCheckResult.message(), cause);
            }

            @Override
            public String toString() {
                return "PeopleCollectionCondition.containsAll(sorted)";
            }
        };
    }

    private static boolean equal(TestUser expectedUser, TestUser actualUser) {
        return
            actualUser.getUsername().equals(expectedUser.getUsername())
                && actualUser.getFirstname().equals(expectedUser.getFirstname())
                && actualUser.getLastname().equals(expectedUser.getLastname())
                && actualUser.getCountry().getName().equals(expectedUser.getCountry().getName())
                && Arrays.equals(actualUser.getCountry().getFlag(), expectedUser.getCountry().getFlag())
                && Arrays.equals(actualUser.getAvatar(), expectedUser.getAvatar());
    }
}

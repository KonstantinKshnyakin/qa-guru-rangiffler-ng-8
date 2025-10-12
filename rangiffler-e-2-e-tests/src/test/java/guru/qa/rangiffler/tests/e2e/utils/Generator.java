package guru.qa.rangiffler.tests.e2e.utils;

import com.github.javafaker.Faker;
import guru.qa.rangiffler.tests.e2e.testdata.Countries;
import guru.qa.rangiffler.tests.e2e.testdata.Images;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import lombok.experimental.UtilityClass;

import javax.annotation.Nonnull;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class Generator {

    private static final Faker FAKER = new Faker();

    public static @Nonnull String genUsername() {
        return FAKER.name().username();
    }

    public static @Nonnull String genFirstname() {
        return FAKER.name().firstName();
    }

    public static @Nonnull String genLastname() {
        return FAKER.name().lastName();
    }

    public static @Nonnull String genUUID() {
        return UUID.randomUUID().toString();
    }

    public static @Nonnull String genPassword() {
        return FAKER.internet().password();
    }

    public static @Nonnull String genPassword(int min, int max) {
        return FAKER.internet().password(min, max);
    }

    public @Nonnull TestUser genTUser() {
        TestUser testUser = new TestUser();
        byte[] avatar = Images.DEFAULT_AVATAR.toBase64Bytes();
        testUser.setUsername(genUsername());
        testUser.setFirstname(genFirstname());
        testUser.setLastname(genLastname());
        testUser.setAvatar(avatar);
        testUser.setCountryCode(randomCountry().getCode());
        testUser.setPassword(genPassword());
        return testUser;
    }

    public static Countries randomCountry() {
        Countries[] values = Countries.values();
        int index = ThreadLocalRandom.current().nextInt(values.length);
        return values[index];
    }
}

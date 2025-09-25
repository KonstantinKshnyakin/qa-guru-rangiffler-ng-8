package guru.qa.rangiffler.tests.e2e.config;

import javax.annotation.Nonnull;

public enum LocalAllConfig implements Config {

    INSTANCE;

    @Override
    public EnvType getEnvType() {
        return EnvType.LOCAL_ALL;
    }

    @Override
    public @Nonnull String frontUrl() {
        return "http://frontend.rangiffler.dc";
    }

    @Override
    public String authUrl() {
        return "http://auth.rangiffler.dc:9000";
    }

    @Override
    public @Nonnull String gatewayUrl() {
        return "http://gateway.rangiffler.dc:8080";
    }

    @Override
    public @Nonnull String countryHost() {
        return "127.0.0.1";
    }

    @Override
    public @Nonnull String photoHost() {
        return "127.0.0.1";
    }

    @Override
    public @Nonnull String userdataHost() {
        return "127.0.0.1";
    }

    @Override
    public @Nonnull String countryJdbcUrl() {
        return "jdbc:postgresql://127.0.0.1:5432/rangiffler-country";
    }

    @Override
    public @Nonnull String authJdbcUrl() {
        return "jdbc:postgresql://127.0.0.1:5432/rangiffler-auth";
    }

    @Override
    public String userdataJdbcUrl() {
        return "jdbc:postgresql://127.0.0.1:5432/rangiffler-userdata";
    }

    @Override
    public String photoJdbcUrl() {
        return "jdbc:postgresql://127.0.0.1:5432/rangiffler-photo";
    }

    @Override
    public String selenoidUrl() {
        return "http://127.0.0.1:4444/wd/hub";
    }

    @Override
    public String allureServerUrl() {
        return "http://127.0.0.1:5050/";
    }
}

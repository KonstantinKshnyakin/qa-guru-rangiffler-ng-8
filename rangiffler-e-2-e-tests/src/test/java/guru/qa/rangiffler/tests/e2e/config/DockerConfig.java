package guru.qa.rangiffler.tests.e2e.config;

import javax.annotation.Nonnull;

public enum DockerConfig implements Config {

    INSTANCE;

    @Override
    public EnvType getEnvType() {
        return EnvType.DOCKER;
    }

    @Override
    public String frontUrl() {
        return "http://frontend.rangiffler.dc";
    }

    @Override
    public String authUrl() {
        return "http://auth.rangiffler.dc:9000";
    }

    @Override
    public String gatewayUrl() {
        return "http://gateway.rangiffler.dc:8080";
    }

    @Override
    public String countryHost() {
        return "country.rangiffler.dc";
    }

    @Override
    public String photoHost() {
        return "photo.rangiffler.dc";
    }

    @Override
    public String userdataHost() {
        return "userdata.rangiffler.dc";
    }

    @Nonnull
    @Override
    public String authJdbcUrl() {
        return "jdbc:postgresql://rangiffler-all-db:5432/rangiffler-auth";
    }

    @Nonnull
    @Override
    public String countryJdbcUrl() {
        return "jdbc:postgresql://rangiffler-all-db:5432/rangiffler-country";
    }

    @Nonnull
    @Override
    public String userdataJdbcUrl() {
        return "jdbc:postgresql://rangiffler-all-db:5432/rangiffler-userdata";
    }

    @Override
    public String photoJdbcUrl() {
        return "jdbc:postgresql://rangiffler-all-db:5432/rangiffler-photo";
    }

    @Override
    public String selenoidUrl() {
        return "http://selenoid:4444/wd/hub";
    }

    @Override
    public String allureServerUrl() {
        final String url = System.getenv("ALLURE_DOCKER_API");
        return url == null
            ? "http://allure:5050/"
            : url;
    }

}

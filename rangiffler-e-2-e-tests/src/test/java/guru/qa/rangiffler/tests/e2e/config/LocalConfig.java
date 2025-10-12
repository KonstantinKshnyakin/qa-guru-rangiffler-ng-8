package guru.qa.rangiffler.tests.e2e.config;

public enum LocalConfig implements Config {

    INSTANCE;

    @Override
    public EnvType getEnvType() {
        return EnvType.LOCAL;
    }

    @Override
    public String authUrl() {
        return "http://auth.rangiffler.dc:9000";
    }

    @Override
    public String gatewayUrl() {
        return "http://127.0.0.1:8080";
    }

    @Override
    public String frontUrl() {
        return "http://127.0.0.1:3001";
    }

    @Override
    public String countryHost() {
        return "127.0.0.1";
    }

    @Override
    public String photoHost() {
        return "127.0.0.1";
    }

    @Override
    public String userdataHost() {
        return "127.0.0.1";
    }

    @Override
    public String countryJdbcUrl() {
        return "jdbc:postgresql://127.0.0.1:5432/rangiffler-country";
    }

    @Override
    public String authJdbcUrl() {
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
        return "http://empty-not-used";
    }

    @Override
    public String allureServerUrl() {
        return "http://empty-not-used";
    }
}

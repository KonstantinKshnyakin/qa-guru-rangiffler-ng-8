package guru.qa.rangiffler.tests.e2e.config;

import org.apache.commons.lang3.StringUtils;

public interface Config {

    Config CFG = Config.getInstance();

    static Config getInstance() {
        String testEnv = System.getProperty("testEnv");
        if ("docker".equals(testEnv)) {
            return DockerConfig.INSTANCE;
        } else if ("local-all".equals(testEnv)) {
            return LocalAllConfig.INSTANCE;
        } else {
            return LocalConfig.INSTANCE;
        }
    }

    EnvType getEnvType();

    String authUrl();

    String gatewayUrl();

    String frontUrl();

    String countryHost();

    String photoHost();

    String userdataHost();

    default int countryPort() {
        return 8063;
    }

    default int photoPort() {
        return 8064;
    }

    default int userdataPort() {
        return 8065;
    }

    String countryJdbcUrl();

    String authJdbcUrl();

    String userdataJdbcUrl();

    String photoJdbcUrl();

    String selenoidUrl();

    String allureServerUrl();

    default String browser() {
        String browser = System.getProperty("browser");
        if (StringUtils.isBlank(browser)) {
            browser = System.getenv("BROWSER");
        }
        if (StringUtils.isBlank(browser)) {
            browser = "chrome";
        }
        return browser;
    }

    enum EnvType {
        DOCKER,
        LOCAL_ALL,
        LOCAL;
    }
}

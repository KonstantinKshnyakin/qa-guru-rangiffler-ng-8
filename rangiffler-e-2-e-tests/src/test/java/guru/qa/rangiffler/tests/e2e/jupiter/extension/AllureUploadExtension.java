package guru.qa.rangiffler.tests.e2e.jupiter.extension;

import com.google.common.collect.Lists;
import guru.qa.rangiffler.tests.e2e.api.model.allure.AllureResult;
import guru.qa.rangiffler.tests.e2e.config.Config;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Assertions;
import org.junit.platform.commons.util.StringUtils;
import retrofit2.Response;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

import static guru.qa.rangiffler.tests.e2e.api.ApiClients.ALLURE_SERVER_CLIENT;
import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

public class AllureUploadExtension implements SuiteExtension {

    private static final String PROJECT_ID = "rangiffler-ng-8";
    public static final String USR_DIR = System.getProperty("user.dir");
    private static final String ALLURE_RESULTS_DIRECTORY = USR_DIR.contains("rangiffler-e-2-e-tests")
        ? USR_DIR + "/build/allure-results"
        : USR_DIR + "/rangiffler-e-2-e-tests/build/allure-results";
    private static String EXECUTION_NAME;
    private static String BUILD_URL;
    private static String EXECUTION_TYPE;

    private static void initVariables() {
        String localRun = "local_run";
        String defaultValue = localRun + "_" + LocalDateTime.now();
        EXECUTION_NAME = System.getenv("HEAD_COMMIT_MESSAGE");
        if (StringUtils.isBlank(EXECUTION_NAME)) {
            EXECUTION_NAME = defaultValue;
        }
        BUILD_URL = System.getenv("BUILD_URL");
        if (StringUtils.isBlank(BUILD_URL)) {
            BUILD_URL = defaultValue;

        }
        EXECUTION_TYPE = System.getenv("EXECUTION_TYPE");
        if (StringUtils.isBlank(EXECUTION_TYPE)) {
            EXECUTION_TYPE = localRun;
        }
    }

    @SneakyThrows
    @Override
    public void afterSuite() {
        if (CFG.getEnvType() != Config.EnvType.LOCAL) {
            initVariables();
            Base64.Encoder encoder = Base64.getEncoder();
            List<AllureResult> allureResults = Files.walk(Paths.get(ALLURE_RESULTS_DIRECTORY))
                .filter(Files::isRegularFile)
                .map(filePath -> {
                    try {
                        byte[] content = Files.readAllBytes(filePath);
                        return new AllureResult(filePath.getFileName().toString(), encoder.encodeToString(content));

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();
            Lists.partition(allureResults, 30)
                .forEach(allureResultsChunk -> {
                        Response<Void> sendResultResp = ALLURE_SERVER_CLIENT.sendResults(PROJECT_ID, allureResultsChunk);
                        Assertions.assertTrue(sendResultResp.isSuccessful());
                    }
                );

            Response<Void> generateReportREsp = ALLURE_SERVER_CLIENT.generateReport(
                PROJECT_ID,
                EXECUTION_NAME,
                BUILD_URL,
                EXECUTION_TYPE
            );
            Assertions.assertTrue(generateReportREsp.isSuccessful());
        }
    }
}

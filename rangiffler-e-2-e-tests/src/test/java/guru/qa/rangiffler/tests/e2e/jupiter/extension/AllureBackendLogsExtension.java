package guru.qa.rangiffler.tests.e2e.jupiter.extension;

import guru.qa.rangiffler.tests.e2e.config.Config.EnvType;
import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.model.TestResult;
import lombok.SneakyThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

public class AllureBackendLogsExtension implements SuiteExtension {

    public static final String caseName = "Rangiffler backend logs";
    public static final List<String> SERVICE_NAMES = List.of("auth", "country", "gateway", "photo", "userdata");

    @SneakyThrows
    @Override
    public void afterSuite() {
        if (CFG.getEnvType() == EnvType.LOCAL) {
            final AllureLifecycle allureLifecycle = Allure.getLifecycle();
            final String caseId = UUID.randomUUID().toString();
            allureLifecycle.scheduleTestCase(new TestResult().setUuid(caseId).setName(caseName));
            allureLifecycle.startTestCase(caseId);
            SERVICE_NAMES.forEach(serviceName -> {
                attachLog(allureLifecycle, serviceName);
            });
            allureLifecycle.stopTestCase(caseId);
            allureLifecycle.writeTestCase(caseId);
        }
    }

    @SneakyThrows
    private void attachLog(AllureLifecycle allureLifecycle, String serviceName) {
        String path = System.getProperty("user.dir");
        allureLifecycle.addAttachment(
            "Rangiffler-%s log".formatted(serviceName),
            "text/html",
            ".log",
            Files.newInputStream(
                Path.of("%s/logs/rangiffler-%s/app.log".formatted(path, serviceName))
            )
        );
    }
}
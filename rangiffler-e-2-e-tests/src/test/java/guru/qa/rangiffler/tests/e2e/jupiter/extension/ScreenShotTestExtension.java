package guru.qa.rangiffler.tests.e2e.jupiter.extension;

import com.fasterxml.jackson.databind.ObjectMapper;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ScreenShotTest;
import guru.qa.rangiffler.tests.e2e.jupiter.model.ScreenDiff;
import guru.qa.rangiffler.tests.e2e.utils.IOUtil;
import io.qameta.allure.Allure;
import lombok.SneakyThrows;
import org.junit.jupiter.api.extension.*;
import org.junit.platform.commons.support.AnnotationSupport;

import java.awt.image.BufferedImage;
import java.lang.reflect.Method;
import java.util.Optional;

public class ScreenShotTestExtension implements ParameterResolver, TestExecutionExceptionHandler {

    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ScreenShotTestExtension.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    public static final String CHECK_SCREENSHOT = "check screenshot";

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        return AnnotationSupport.isAnnotated(extensionContext.getRequiredTestMethod(), ScreenShotTest.class) &&
            parameterContext.getParameter().getType().isAssignableFrom(BufferedImage.class);
    }

    @SneakyThrows
    @Override
    public BufferedImage resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        ScreenShotTest screenShotTest = extensionContext.getRequiredTestMethod().getAnnotation(ScreenShotTest.class);
        return IOUtil.getBufferedImage(screenShotTest.value());
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        if (throwable instanceof AssertionError err && err.getMessage().contains(CHECK_SCREENSHOT)) {
            Optional<Method> optMethod = context.getTestMethod();
            if (optMethod.isPresent()) {
                Optional<ScreenShotTest> optionalAnno = AnnotationSupport.findAnnotation(
                    optMethod.get(), ScreenShotTest.class
                );
                if (optionalAnno.isPresent()) {
                    ScreenShotTest annotation = optionalAnno.get();
                    BufferedImage expected = getExpected();
                    BufferedImage actual = getActual();
                    if (annotation.rewriteExpected()) {
                        IOUtil.writeBufferedImage(actual, annotation.value());
                    } else {
                        ScreenDiff screenDiff = ScreenDiff.of(
                            expected,
                            actual,
                            getDiff()
                        );
                        Allure.addAttachment(
                            "Screenshot diff",
                            "application/vnd.allure.image.diff",
                            objectMapper.writeValueAsString(screenDiff)
                        );
                    }
                } else {
                    throw new IllegalStateException("Не найдена аннотация ScreenShotTest");
                }
            }
        }
        throw throwable;
    }

    public static void setExpected(BufferedImage expected) {
        TestMethodContextExtension.context().getStore(NAMESPACE).put("expected", expected);
    }

    public static BufferedImage getExpected() {
        return TestMethodContextExtension.context().getStore(NAMESPACE).get("expected", BufferedImage.class);
    }

    public static void setActual(BufferedImage actual) {
        TestMethodContextExtension.context().getStore(NAMESPACE).put("actual", actual);
    }

    public static BufferedImage getActual() {
        return TestMethodContextExtension.context().getStore(NAMESPACE).get("actual", BufferedImage.class);
    }

    public static void setDiff(BufferedImage diff) {
        TestMethodContextExtension.context().getStore(NAMESPACE).put("diff", diff);
    }

    public static BufferedImage getDiff() {
        return TestMethodContextExtension.context().getStore(NAMESPACE).get("diff", BufferedImage.class);
    }
}
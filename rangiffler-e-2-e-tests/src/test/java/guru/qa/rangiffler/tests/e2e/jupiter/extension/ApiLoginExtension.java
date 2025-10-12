package guru.qa.rangiffler.tests.e2e.jupiter.extension;


import com.codeborne.selenide.Selenide;
import guru.qa.rangiffler.tests.e2e.api.core.ThreadSafeCookieStore;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.TUser;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.Token;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.*;
import org.junit.platform.commons.support.AnnotationSupport;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.InvalidCookieDomainException;

import java.util.Optional;

import static guru.qa.rangiffler.tests.e2e.api.ApiClients.AUTH_REST_CLIENT;
import static guru.qa.rangiffler.tests.e2e.api.core.ThreadSafeCookieStore.JSESSIONID;
import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

public class ApiLoginExtension implements BeforeEachCallback, ParameterResolver {

    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ApiLoginExtension.class);

    @Override
    public void beforeEach(ExtensionContext extensionContext) {
        Optional<ApiLogin> optApiLoginAnno = AnnotationSupport.findAnnotation(
            extensionContext.getRequiredTestClass(),
            ApiLogin.class
        ).or(
            () -> AnnotationSupport.findAnnotation(
                extensionContext.getTestMethod(),
                ApiLogin.class
            )
        );
        Optional<TUser> optTestUserAnno = AnnotationSupport.findAnnotation(
            extensionContext.getRequiredTestMethod(),
            TUser.class
        );

        if (optApiLoginAnno.isPresent() && optTestUserAnno.isPresent()) {
            TestUser userFromUserExtension = UserExtension.getTestUser();
            String token = AUTH_REST_CLIENT.successLoginAdnGetToken(userFromUserExtension.getUsername(), userFromUserExtension.getPassword());
            setToken(token);
            if (optApiLoginAnno.get().setupBrowser()) {
                addTokenAndCookieToBrowser(token);
            }
        }
    }

    private static void addTokenAndCookieToBrowser(String token) {
        Allure.step("Подкладываем токен и куки", () -> {
            Selenide.open(CFG.frontUrl());
            Selenide.localStorage().setItem("id_token", token);
            Selenide.Wait().until(webDriver -> {
                try {
                    webDriver.manage().addCookie(getJsessionIdCookie());
                    return true;
                } catch (InvalidCookieDomainException e) {
                    return false;
                }
            });
        });
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        return parameterContext.getParameter().getType().isAssignableFrom(String.class)
            && AnnotationSupport.isAnnotated(parameterContext.getParameter(), Token.class);
    }

    @Override
    public String resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        return "Bearer " + getToken();
    }

    public static void setToken(String token) {
        TestMethodContextExtension.context().getStore(NAMESPACE).put("token", token);
    }

    public static String getToken() {
        return TestMethodContextExtension.context().getStore(NAMESPACE).get("token", String.class);
    }

    public static Cookie getJsessionIdCookie() {
        return new Cookie(
            JSESSIONID,
            ThreadSafeCookieStore.INSTANCE.jSessionIdValue()
        );
    }
}

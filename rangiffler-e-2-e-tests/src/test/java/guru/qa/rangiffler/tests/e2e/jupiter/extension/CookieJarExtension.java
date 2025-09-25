package guru.qa.rangiffler.tests.e2e.jupiter.extension;


import guru.qa.rangiffler.tests.e2e.api.core.ThreadSafeCookieStore;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class CookieJarExtension implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) {
        ThreadSafeCookieStore.INSTANCE.removeAll();
    }
}

package guru.qa.rangiffler.tests.e2e.jupiter.extension;

import guru.qa.rangiffler.tests.e2e.db.logging.AllureSqlAppender;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class SqlLogExtension implements AfterEachCallback {

    @Override
    public void afterEach(ExtensionContext context) {
        AllureSqlAppender.attach();
    }
}

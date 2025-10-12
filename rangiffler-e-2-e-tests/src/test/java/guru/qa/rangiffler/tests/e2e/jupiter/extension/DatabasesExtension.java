package guru.qa.rangiffler.tests.e2e.jupiter.extension;

import guru.qa.rangiffler.tests.e2e.db.tpl.Connections;
import guru.qa.rangiffler.tests.e2e.db.tpl.XaTransactionTemplate;

public class DatabasesExtension implements SuiteExtension {

    @Override
    public void afterSuite() {
        Connections.closeAllConnections();
        XaTransactionTemplate.closeTransactionManager();
    }
}

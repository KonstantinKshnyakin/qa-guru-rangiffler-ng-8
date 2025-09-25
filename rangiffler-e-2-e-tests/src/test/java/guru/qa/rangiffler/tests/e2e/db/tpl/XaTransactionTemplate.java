package guru.qa.rangiffler.tests.e2e.db.tpl;

import com.atomikos.icatch.jta.UserTransactionImp;
import com.atomikos.icatch.jta.UserTransactionManager;
import jakarta.transaction.SystemException;
import jakarta.transaction.UserTransaction;

import javax.annotation.Nullable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

public class XaTransactionTemplate {

    private final AtomicBoolean closeAfterAction = new AtomicBoolean(true);
    private final JdbcConnectionHolders holders;
    private static final UserTransactionManager utm;

    public XaTransactionTemplate(String... jdbcUrl) {
        this.holders = Connections.holders(jdbcUrl);
    }

    static {
        utm = new UserTransactionManager();
        try {
            utm.init();
        } catch (SystemException e) {
            throw new RuntimeException(e);
        }
    }

    public final <T> @Nullable T execute(Supplier<T> supplier) {
        UserTransaction ut = new UserTransactionImp();
        try {
            ut.begin();
            T result = supplier.get();
            ut.commit();
            return result;
        } catch (Exception e) {
            try {
                ut.rollback();
            } catch (SystemException ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException(e);
        } finally {
            if (closeAfterAction.get()) {
                holders.close();
            }
        }
    }

    public static void closeTransactionManager() {
        utm.close();
    }
}

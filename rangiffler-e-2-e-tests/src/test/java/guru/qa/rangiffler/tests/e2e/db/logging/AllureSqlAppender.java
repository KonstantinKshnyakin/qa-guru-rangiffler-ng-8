package guru.qa.rangiffler.tests.e2e.db.logging;

import com.github.vertical_blank.sqlformatter.SqlFormatter;
import com.github.vertical_blank.sqlformatter.languages.Dialect;
import com.p6spy.engine.logging.Category;
import com.p6spy.engine.spy.appender.StdoutLogger;
import io.qameta.allure.attachment.AttachmentData;
import io.qameta.allure.attachment.AttachmentProcessor;
import io.qameta.allure.attachment.DefaultAttachmentProcessor;
import io.qameta.allure.attachment.FreemarkerAttachmentRenderer;
import org.apache.commons.lang3.StringUtils;

import static org.apache.commons.lang3.StringUtils.substringBetween;

public class AllureSqlAppender extends StdoutLogger {

    private static final ThreadLocal<StringBuilder> sqlLog = ThreadLocal.withInitial(StringBuilder::new);

    private static final AttachmentProcessor<AttachmentData> attachmentProcessor = new DefaultAttachmentProcessor();

    @Override
    public void logSQL(int connectionId, String now, long elapsed, Category category, String prepared, String sql, String url) {
        if (StringUtils.isNotEmpty(sql)) {
            sqlLog.get().append("-- ")
                .append(sql.split("\\s+")[0].toUpperCase())
                .append(" request to: ")
                .append(substringBetween(url, "5432/", "?"))
                .append("\n")
                .append(SqlFormatter.of(Dialect.PostgreSql).format(sql))
                .append("\n\n");
        }
    }

    public static void attach() {
        String allSql = sqlLog.get().toString();
        if (!allSql.isEmpty()) {
            SqlAttachmentData attachmentData = new SqlAttachmentData("SQL log", allSql);
            attachmentProcessor.addAttachment(attachmentData, new FreemarkerAttachmentRenderer("sql-attachment.ftl"));
        }
        sqlLog.remove();
    }
}

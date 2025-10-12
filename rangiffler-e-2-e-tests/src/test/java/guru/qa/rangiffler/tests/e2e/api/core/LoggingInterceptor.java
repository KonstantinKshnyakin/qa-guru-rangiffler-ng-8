package guru.qa.rangiffler.tests.e2e.api.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

@Slf4j
public class LoggingInterceptor implements Interceptor {

    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_BLUE = "\u001B[34m";

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final ObjectWriter prettyPrinter = mapper.writerWithDefaultPrettyPrinter();

    private final Set<String> ignoredFields;

    private LoggingInterceptor() {
        this.ignoredFields = Set.of();
    }

    private LoggingInterceptor(Collection<String> ignoredFields) {
        this.ignoredFields = new HashSet<>(ignoredFields);
    }

    public static LoggingInterceptor create(Collection<String> fieldsIgnoredLogging) {
        return new LoggingInterceptor(fieldsIgnoredLogging);
    }

    public static LoggingInterceptor create() {
        return new LoggingInterceptor();
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();

        String requestBody = null;
        if (request.body() != null) {
            Buffer buffer = new Buffer();
            request.body().writeTo(buffer);
            requestBody = buffer.readString(StandardCharsets.UTF_8);
            requestBody = tryPrettyPrint(requestBody);
        }

        String reqLog = new StringBuilder()
            .append("\n===== HTTP REQUEST =====\n")
            .append(request.method()).append(" ").append(request.url()).append("\n")
            .append("Headers:\n").append(request.headers()).append("\n")
            .append("Body:\n").append(requestBody != null ? requestBody : "<empty>").append("\n")
            .append("========================\n")
            .toString();

        log.info(reqLog);

        Response response;
        try {
            response = chain.proceed(request);
        } catch (Exception e) {
            log.error(ANSI_RED + "[HTTP ERROR] " + e.getMessage() + ANSI_RESET, e);
            throw e;
        }

        ResponseBody responseBody = response.peekBody(Long.MAX_VALUE);
        String responseString = tryPrettyPrint(responseBody.string());

        String color;
        if (response.code() >= 200 && response.code() < 300) {
            color = ANSI_GREEN;
        } else if (response.code() >= 300 && response.code() < 400) {
            color = ANSI_YELLOW;
        } else if (response.code() >= 100 && response.code() < 200) {
            color = ANSI_BLUE;
        } else {
            color = ANSI_RED;
        }

        String respLog = new StringBuilder()
            .append("\n===== HTTP RESPONSE =====\n")
            .append("Status: ").append(response.code()).append(" ").append(response.message()).append("\n")
            .append("Headers:\n").append(response.headers()).append("\n")
            .append("Body:\n").append(responseString).append("\n")
            .append("=========================\n")
            .toString();

        log.info(color + respLog + ANSI_RESET);

        return response;
    }

    private String tryPrettyPrint(String raw) {
        try {
            JsonNode json = mapper.readTree(raw);
            maskIgnoredFields(json, ignoredFields);
            return prettyPrinter.writeValueAsString(json);
        } catch (Exception e) {
            return raw;
        }
    }

    private void maskIgnoredFields(JsonNode node, Set<String> ignoredFields) {
        if (node == null) {
            return;
        }
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;
            Iterator<String> fieldNames = obj.fieldNames();
            while (fieldNames.hasNext()) {
                String field = fieldNames.next();
                JsonNode child = obj.get(field);

                if (ignoredFields.contains(field.toLowerCase())) {
                    obj.put(field, "<ignored field for log>");
                } else {
                    maskIgnoredFields(child, ignoredFields);
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                maskIgnoredFields(child, ignoredFields);
            }
        }
    }
}


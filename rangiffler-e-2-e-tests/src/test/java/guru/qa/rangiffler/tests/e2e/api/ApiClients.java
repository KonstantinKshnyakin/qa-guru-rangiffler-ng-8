package guru.qa.rangiffler.tests.e2e.api;

import guru.qa.rangiffler.tests.e2e.api.core.LoggingInterceptor;
import guru.qa.rangiffler.tests.e2e.api.core.ResponseCallAdapterFactory;
import guru.qa.rangiffler.tests.e2e.api.core.TestResponseCallAdapterFactory;
import guru.qa.rangiffler.tests.e2e.api.core.ThreadSafeCookieStore;
import io.qameta.allure.okhttp3.AllureOkHttp3;
import lombok.Setter;
import lombok.experimental.Accessors;
import okhttp3.Interceptor;
import okhttp3.JavaNetCookieJar;
import okhttp3.OkHttpClient;
import retrofit2.CallAdapter;
import retrofit2.Converter;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

public class ApiClients {

    public static final AllureServerRestClient ALLURE_SERVER_CLIENT = ApiClientBuilder.defaultBuilder(
            CFG.allureServerUrl(), AllureServerRestClient.class
        )
        .setFieldsIgnoredLogging("content_base64", "current_files", "allure_results_files")
        .setEnableLogging(false)
        .setEnableAllureAttach(false)
        .build();

    public static final AuthRestClient AUTH_REST_CLIENT = ApiClientBuilder.defaultBuilder(
            CFG.authUrl(), AuthRestClient.class
        )
        .setFollowingRedirect(true)
        .setEnableLogging(false)
        .setAdapterFactory(TestResponseCallAdapterFactory.create())
        .build();

    @Setter
    @Accessors(chain = true)
    private static class ApiClientBuilder<T> {
        private String baseUrl;
        private Class<T> apiClass;
        private Converter.Factory converterFactory = JacksonConverterFactory.create();
        private CallAdapter.Factory adapterFactory = ResponseCallAdapterFactory.create();
        private boolean followingRedirect = false;
        private boolean enableLogging = true;
        private boolean enableAllureAttach = true;
        private List<Interceptor> interceptors = new ArrayList<>();
        private Set<String> fieldsIgnoredLogging = new HashSet<>();


        public ApiClientBuilder<T> setFieldsIgnoredLogging(String... fieldsIgnoredLogging) {
            this.fieldsIgnoredLogging = Set.of(fieldsIgnoredLogging);
            return this;
        }

        public static <T> ApiClientBuilder<T> defaultBuilder(String baseUrl, Class<T> apiClass) {
            return new ApiClientBuilder<T>()
                .setBaseUrl(baseUrl)
                .setApiClass(apiClass);
        }

        public T build() {
            OkHttpClient okHttpClient = buildOkHttpClient();
            Retrofit.Builder retrofitBuilder = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(converterFactory);
            if (adapterFactory != null) {
                retrofitBuilder.addCallAdapterFactory(adapterFactory);
            }
            return retrofitBuilder.build().create(apiClass);
        }

        private OkHttpClient buildOkHttpClient() {
            OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .cookieJar(new JavaNetCookieJar(
                    new CookieManager(
                        ThreadSafeCookieStore.INSTANCE,
                        CookiePolicy.ACCEPT_ALL
                    )
                ))
                .followRedirects(followingRedirect);
            if (enableAllureAttach) {
                builder.addNetworkInterceptor(
                    new AllureOkHttp3()
                        .setRequestTemplate("http-request-custom.ftl")
                        .setResponseTemplate("http-response-custom.ftl")
                );
            }
            for (Interceptor interceptor : interceptors) {
                builder.addNetworkInterceptor(interceptor);
            }
            if (enableLogging) {
                builder.addNetworkInterceptor(
                    LoggingInterceptor.create(fieldsIgnoredLogging)
                );
            }
            return builder
                .build();
        }
    }
}

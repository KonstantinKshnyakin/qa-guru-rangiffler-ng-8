package guru.qa.rangiffler.tests.e2e.test.gql;

import com.apollographql.adapter.core.DateAdapter;
import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.apollo.api.Error;
import com.apollographql.apollo.api.Mutation;
import com.apollographql.apollo.api.Query;
import com.apollographql.java.client.ApolloCall;
import com.apollographql.java.client.ApolloClient;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.rangiffler.tests.e2e.api.core.LoggingInterceptor;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.ApiLogin;
import guru.qa.rangiffler.tests.e2e.jupiter.annotation.meta.GqlTest;
import guru.qa.rangiffler.tests.e2e.jupiter.extension.ApiLoginExtension;
import io.qameta.allure.okhttp3.AllureOkHttp3;
import okhttp3.OkHttpClient;
import org.junit.jupiter.api.Assertions;
import rangiffler.type.Date;

import java.util.List;
import java.util.Set;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

@ApiLogin(setupBrowser = false)
@GqlTest
public class BaseGraphQlTest {

    protected static final ApolloClient apolloClient = new ApolloClient.Builder()
        .serverUrl(CFG.gatewayUrl() + "/graphql")
        .addCustomScalarAdapter(Date.type, DateAdapter.INSTANCE)
        .okHttpClient(
            new OkHttpClient.Builder()
                .addNetworkInterceptor(new AllureOkHttp3())
                .addNetworkInterceptor(LoggingInterceptor.create(Set.of("flag", "avatar")))
                .build()
        ).build();

    protected <T extends Query.Data> ApolloResponse<T> executeQuery(Query<T> query) {
        ApolloCall<T> call = apolloClient.query(query)
            .addHttpHeader("Authorization", "Bearer " + ApiLoginExtension.getToken());
        System.out.println("Bearer " + ApiLoginExtension.getToken());
        return Rx2Apollo.single(call).blockingGet();
    }

    protected <T extends Query.Data> T executeSuccessQuery(Query<T> query) {
        ApolloResponse<T> response = executeQuery(query);
        return Assertions.assertDoesNotThrow(response::dataOrThrow);
    }

    protected <T extends Query.Data> List<Error> executeErrorQuery(Query<T> query) {
        ApolloResponse<T> response = executeQuery(query);
        Assertions.assertTrue(response.hasErrors());
        return response.errors;
    }

    protected <T extends Mutation.Data> ApolloResponse<T> executeMutation(Mutation<T> mutation) {
        ApolloCall<T> call = apolloClient.mutation(mutation)
            .addHttpHeader("authorization", "Bearer " + ApiLoginExtension.getToken());
        return Rx2Apollo.single(call).blockingGet();
    }

    protected <T extends Mutation.Data> T executeSuccessMutation(Mutation<T> mutation) {
        ApolloResponse<T> response = executeMutation(mutation);
        return Assertions.assertDoesNotThrow(response::dataOrThrow);
    }
}

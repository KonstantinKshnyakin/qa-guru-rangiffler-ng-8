package guru.qa.rangiffler.tests.e2e.api;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import guru.qa.rangiffler.tests.e2e.api.core.TestResponse;
import guru.qa.rangiffler.tests.e2e.api.core.ThreadSafeCookieStore;
import guru.qa.rangiffler.tests.e2e.api.model.OAuthTokenResponse;
import guru.qa.rangiffler.tests.e2e.utils.OAuthUtils;
import io.qameta.allure.Step;
import org.junit.jupiter.api.Assertions;
import retrofit2.http.*;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import static guru.qa.rangiffler.tests.e2e.config.Config.CFG;

@ParametersAreNonnullByDefault
public interface AuthRestClient {


    @GET("login")
    TestResponse<Void, Void> loginGet();

    @FormUrlEncoded
    @POST("login")
    TestResponse<Void, Void> loginPost(@Field("_csrf") String csrf,
                                       @Field("username") String username,
                                       @Field("password") String password);

    @GET("register")
    TestResponse<Void, Void> registerGet();

    @FormUrlEncoded
    @POST("register")
    TestResponse<Void, Void> registerPost(@Field("_csrf") String csrf,
                                          @Field("username") String username,
                                          @Field("password") String password,
                                          @Field("passwordSubmit") String passwordSubmit);

    @GET("oauth2/authorize")
    TestResponse<Void, Void> authorizeGet(@Query("response_type") String responseType,
                                          @Query("client_id") String clientId,
                                          @Query("scope") String scope,
                                          @Query(value = "redirect_uri", encoded = true) String redirectUri,
                                          @Query("code_challenge") String codeChallenge,
                                          @Query("code_challenge_method") String codeChallengeMethod
    );

    @FormUrlEncoded
    @POST("oauth2/token")
    TestResponse<OAuthTokenResponse, Void> tokenPost(@Field("code") String code,
                                                     @Field(value = "redirect_uri", encoded = true) String redirectUri,
                                                     @Field("code_verifier") String codeVerifier,
                                                     @Field("grant_type") String grantType,
                                                     @Field(value = "client_id") String client);

    private TestResponse<Void, Void> loginPost(String username,
                                               String password) {
        return loginPost(ThreadSafeCookieStore.INSTANCE.xsrfValue(), username, password);
    }

    private TestResponse<Void, Void> authorizeGet(String codeChallenge) {
        String redirectUri = CFG.frontUrl() + "/authorized";
        return authorizeGet(
            "code",
            "client",
            "openid",
            redirectUri,
            codeChallenge,
            "S256"
        );
    }

    private TestResponse<OAuthTokenResponse, Void> tokenPost(String code, String codeVerifier) {
        String redirectUri = CFG.frontUrl() + "/authorized";
        return tokenPost(
            code,
            redirectUri,
            codeVerifier,
            "authorization_code",
            "client"
        );
    }

    @Step("Логин пользователя через OAuth2 и получение токенов")
    default @Nonnull OAuthTokenResponse successLogin(@Nonnull String username, @Nonnull String password) {
        String codeVerifier = OAuthUtils.generateCodeVerifier();
        String codeChallenge = OAuthUtils.generateCodeChallenge(codeVerifier);
        TestResponse<Void, Void> authResponse = authorizeGet(codeChallenge);
        Assertions.assertTrue(authResponse.isSuccessful());

        TestResponse<Void, Void> loginResponse = loginPost(username, password);
        String url = loginResponse.getOkhttpRawResponse().request().url().toString();
        String code = StringUtils.substringAfter(url, "code=");
        Assertions.assertTrue(loginResponse.isSuccessful());

        TestResponse<OAuthTokenResponse, Void> tokenResponse = tokenPost(code, codeVerifier);
        Assertions.assertTrue(tokenResponse.isSuccessful());

        OAuthTokenResponse oauthBody = tokenResponse.getBody();
        Assertions.assertNotNull(oauthBody);
        Assertions.assertNotNull(oauthBody.accessToken());
        Assertions.assertNotNull(oauthBody.idToken());
        return oauthBody;
    }

    default String successLoginAdnGetToken(@Nonnull String username, @Nonnull String password) {
        return successLogin(username, password).idToken();
    }
}

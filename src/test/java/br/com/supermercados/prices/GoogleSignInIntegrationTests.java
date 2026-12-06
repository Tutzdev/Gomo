package br.com.supermercados.prices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.util.UriComponentsBuilder;

import br.com.supermercados.prices.auth.SessionCookies;
import br.com.supermercados.prices.auth.google.GoogleIdentity;
import br.com.supermercados.prices.auth.google.GoogleTokenExchange;
import br.com.supermercados.prices.support.PostgresTestDatabase;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GoogleSignInIntegrationTests {

    private static final String PASSWORD = "synthetic-test-password";
    private static final String SITE = "http://localhost";
    private static final String SESSION_COOKIE = "__Host-gomo_session";
    private static final String GOOGLE_COOKIE = "__Secure-gomo_google";
    private static final String CLIENT_ID = "client-id.apps.googleusercontent.com";
    private static final String PICTURE = "https://lh3.googleusercontent.com/a/foto-sintetica";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcTemplate jdbc;

    @MockitoBean private GoogleTokenExchange tokenExchange;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        PostgresTestDatabase.register(registry);
        registry.add("app.auth.google.client-id", () -> CLIENT_ID);
        registry.add("app.auth.google.client-secret", () -> "client-secret");
    }

    @Test
    void configTellsTheSiteThatGoogleSignInIsOn() throws Exception {
        mvc.perform(get("/api/v1/auth/google/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true));
    }

    @Test
    void startSendsTheVisitorToGoogleWithStateAndPkce() throws Exception {
        MockHttpServletResponse response = start("/entrar?via=google&depois=/app");

        Map<String, String> query = query(response);

        assertThat(response.getRedirectedUrl()).startsWith("https://accounts.google.com/o/oauth2/v2/auth?");
        assertThat(query).containsEntry("client_id", CLIENT_ID)
                .containsEntry("redirect_uri", "http://localhost/api/v1/auth/google/callback")
                .containsEntry("response_type", "code")
                .containsEntry("scope", "openid email profile")
                .containsEntry("code_challenge_method", "S256")
                .containsKeys("state", "code_challenge");

        assertThat(response.getHeader(HttpHeaders.SET_COOKIE)).startsWith(GOOGLE_COOKIE + "=")
                .contains("HttpOnly", "Secure", "SameSite=Lax", "Path=/api/v1/auth/google", "Max-Age=600");
    }

    @Test
    void newGoogleAccountIsVerifiedHasThePhotoAndNoPassword() throws Exception {
        String email = UUID.randomUUID() + "@gmail.com";
        googleAnswers(new GoogleIdentity(UUID.randomUUID().toString(), email, "Pessoa do Google", PICTURE));

        MockHttpServletResponse response = signInWithGoogle("/entrar?via=google&depois=/app");

        assertThat(response.getRedirectedUrl()).isEqualTo("/entrar?via=google&depois=/app");

        Cookie session = sessionCookie(response);

        mvc.perform(get("/api/v1/users/me").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.name").value("Pessoa do Google"))
                .andExpect(jsonPath("$.emailVerified").value(true))
                .andExpect(jsonPath("$.hasPassword").value(false))
                .andExpect(jsonPath("$.pictureUrl").value(PICTURE))
                .andExpect(jsonPath("$.premium").value(false));
    }

    @Test
    void nextSignInFindsTheSameAccountByGoogleIdAndRefreshesThePhoto() throws Exception {
        String subject = UUID.randomUUID().toString();
        String email = UUID.randomUUID() + "@gmail.com";
        String newPicture = PICTURE + "-nova";

        googleAnswers(new GoogleIdentity(subject, email, "Pessoa do Google", PICTURE));
        signInWithGoogle("/app");
        googleAnswers(new GoogleIdentity(subject, "outro-" + email, "Pessoa do Google", newPicture));

        Cookie session = sessionCookie(signInWithGoogle("/app"));

        mvc.perform(get("/api/v1/users/me").cookie(session))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.pictureUrl").value(newPicture));
        assertThat(jdbc.queryForObject("select count(*) from app_users where google_subject = ?", Long.class, subject))
                .isOne();
    }

    @Test
    void confirmedPasswordAccountIsLinkedAndKeepsItsPassword() throws Exception {
        String email = register();
        jdbc.update("update app_users set email_verified_at = current_timestamp where email = ?", email);
        googleAnswers(new GoogleIdentity(UUID.randomUUID().toString(), email.toUpperCase(), "Outro nome", PICTURE));

        Cookie session = sessionCookie(signInWithGoogle("/app"));

        mvc.perform(get("/api/v1/users/me").cookie(session))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.name").value("Pessoa sintética"))
                .andExpect(jsonPath("$.hasPassword").value(true))
                .andExpect(jsonPath("$.pictureUrl").value(PICTURE));
        passwordLogin(email).andExpect(status().isOk());
    }

    @Test
    void unconfirmedAccountWithTheSameEmailLosesThePasswordSomeoneElseChose() throws Exception {
        String email = register();
        String squatterSession = bearerToken(passwordLogin(email));
        googleAnswers(new GoogleIdentity(UUID.randomUUID().toString(), email, "Dona do e-mail", PICTURE));

        Cookie session = sessionCookie(signInWithGoogle("/app"));

        mvc.perform(get("/api/v1/users/me").cookie(session))
                .andExpect(jsonPath("$.emailVerified").value(true))
                .andExpect(jsonPath("$.hasPassword").value(false));
        passwordLogin(email).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + squatterSession))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongStateIsRefusedWithoutAskingGoogle() throws Exception {
        MockHttpServletResponse started = start("/app");

        MockHttpServletResponse response = mvc.perform(get("/api/v1/auth/google/callback")
                        .param("code", "code-from-google")
                        .param("state", "another-state")
                        .cookie(started.getCookie(GOOGLE_COOKIE)))
                .andExpect(status().isFound())
                .andReturn().getResponse();

        assertThat(response.getRedirectedUrl()).isEqualTo("/entrar?erro=google");
        assertThat(response.getCookie(SESSION_COOKIE)).isNull();
        verify(tokenExchange, never()).exchange(any(), any(), any());
    }

    @Test
    void callbackWithoutTheStartCookieIsRefused() throws Exception {
        mvc.perform(get("/api/v1/auth/google/callback").param("code", "code").param("state", "state"))
                .andExpect(status().isFound())
                .andExpect(header().string(HttpHeaders.LOCATION, "/entrar?erro=google"));
    }

    @Test
    void cancellingOnGoogleReturnsToTheSignInPage() throws Exception {
        mvc.perform(get("/api/v1/auth/google/callback").param("error", "access_denied"))
                .andExpect(status().isFound())
                .andExpect(header().string(HttpHeaders.LOCATION, "/entrar?erro=google-cancelado"));
    }

    @Test
    void foreignNextFallsBackToTheApp() throws Exception {
        googleAnswers(new GoogleIdentity(UUID.randomUUID().toString(), UUID.randomUUID() + "@gmail.com", null, null));

        MockHttpServletResponse response = signInWithGoogle("//evil.example.test/app");

        assertThat(response.getRedirectedUrl()).isEqualTo("/app");
        mvc.perform(get("/api/v1/users/me").cookie(sessionCookie(response)))
                .andExpect(jsonPath("$.pictureUrl").doesNotExist());
    }

    @Test
    void googleOnlyAccountIsToldToCreateAPasswordByEmail() throws Exception {
        googleAnswers(new GoogleIdentity(UUID.randomUUID().toString(), UUID.randomUUID() + "@gmail.com", "Pessoa", null));
        Cookie session = sessionCookie(signInWithGoogle("/app"));

        mvc.perform(post("/api/v1/auth/password").cookie(session).header(HttpHeaders.ORIGIN, SITE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("currentPassword", "x", "newPassword", PASSWORD))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                    "Sua conta entra com o Google. Para criar uma senha, use Esqueci minha senha."));
    }

    @Test
    void googleOnlyAccountIsDeletedWithTheWordExcluir() throws Exception {
        String subject = UUID.randomUUID().toString();
        googleAnswers(new GoogleIdentity(subject, UUID.randomUUID() + "@gmail.com", "Pessoa", PICTURE));
        Cookie session = sessionCookie(signInWithGoogle("/app"));

        deleteAccount(session, Map.of()).andExpect(status().isBadRequest());
        deleteAccount(session, Map.of("confirmation", "excluir")).andExpect(status().isBadRequest());
        deleteAccount(session, Map.of("confirmation", "EXCLUIR")).andExpect(status().isNoContent());

        assertThat(jdbc.queryForObject("select count(*) from app_users where google_subject = ?", Long.class, subject))
                .isZero();
    }

    @Test
    void passwordAccountStillNeedsThePasswordToBeDeleted() throws Exception {
        String email = register();
        Cookie session = sessionCookie(mvc.perform(post("/api/v1/auth/login")
                        .header(SessionCookies.MODE_HEADER, SessionCookies.MODE_COOKIE)
                        .header(HttpHeaders.ORIGIN, SITE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials(email)))
                .andReturn().getResponse());

        deleteAccount(session, Map.of("confirmation", "EXCLUIR")).andExpect(status().isForbidden());
        deleteAccount(session, Map.of("password", PASSWORD)).andExpect(status().isNoContent());
    }

    @Test
    void dataExportShowsTheGoogleLink() throws Exception {
        String subject = UUID.randomUUID().toString();
        googleAnswers(new GoogleIdentity(subject, UUID.randomUUID() + "@gmail.com", "Pessoa", PICTURE));
        Cookie session = sessionCookie(signInWithGoogle("/app"));

        mvc.perform(get("/api/v1/users/me/export").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conta.temSenha").value(false))
                .andExpect(jsonPath("$.conta.idNoGoogle").value(subject))
                .andExpect(jsonPath("$.conta.fotoDoGoogle").value(PICTURE));
    }

    private void googleAnswers(GoogleIdentity identity) {
        when(tokenExchange.exchange(
            eq("code-from-google"),
            any(),
            eq("http://localhost/api/v1/auth/google/callback")))
                .thenReturn(identity);
    }

    private MockHttpServletResponse signInWithGoogle(String next) throws Exception {
        MockHttpServletResponse started = start(next);

        return mvc.perform(get("/api/v1/auth/google/callback")
                        .param("code", "code-from-google")
                        .param("state", query(started).get("state"))
                        .cookie(started.getCookie(GOOGLE_COOKIE)))
                .andExpect(status().isFound())
                .andReturn().getResponse();
    }

    private MockHttpServletResponse start(String next) throws Exception {
        return mvc.perform(get("/api/v1/auth/google/start").param("next", next))
                .andExpect(status().isFound())
                .andReturn().getResponse();
    }

    private static Map<String, String> query(MockHttpServletResponse response) {
        return UriComponentsBuilder.fromUri(URI.create(response.getRedirectedUrl()))
                .build()
                .getQueryParams()
                .toSingleValueMap()
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> URLDecoder.decode(entry.getValue(), StandardCharsets.UTF_8)));
    }

    private ResultActions deleteAccount(Cookie session, Map<String, String> body) throws Exception {
        return mvc.perform(delete("/api/v1/users/me").cookie(session).header(HttpHeaders.ORIGIN, SITE)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(body)));
    }

    private String register() throws Exception {
        String email = UUID.randomUUID() + "@example.com";

        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("name", "Pessoa sintética", "email", email, "password", PASSWORD))))
                .andExpect(status().isAccepted());

        return email;
    }

    private ResultActions passwordLogin(String email) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(credentials(email)));
    }

    private String bearerToken(ResultActions login) throws Exception {
        return json.readTree(login.andReturn().getResponse().getContentAsByteArray()).path("accessToken").asString();
    }

    private String credentials(String email) {
        return json.writeValueAsString(Map.of("email", email, "password", PASSWORD));
    }

    private static Cookie sessionCookie(MockHttpServletResponse response) {
        Cookie cookie = response.getCookie(SESSION_COOKIE);

        assertThat(cookie).isNotNull();

        return cookie;
    }
}

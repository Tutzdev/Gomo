package br.com.supermercados.prices.auth.google;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

class GoogleIdTokenReaderTest {

    private static final Instant NOW = Instant.parse("2026-12-06T12:00:00Z");
    private static final String CLIENT_ID = "client-id.apps.googleusercontent.com";

    private final ObjectMapper json = JsonMapper.builder().build();

    private final GoogleIdTokenReader reader = new GoogleIdTokenReader(
        properties(),
        json,
        Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void validTokenBecomesTheGoogleIdentity() {
        GoogleIdentity identity = reader.read(token(claims()));

        assertThat(identity.subject()).isEqualTo("1234567890");
        assertThat(identity.email()).isEqualTo("pessoa@gmail.com");
        assertThat(identity.name()).isEqualTo("Pessoa do Google");
        assertThat(identity.pictureUrl()).isEqualTo("https://lh3.googleusercontent.com/a/foto");
    }

    @Test
    void tokenIssuedForAnotherClientIsRefused() {
        Map<String, Object> claims = claims();
        claims.put("aud", "another-client");

        assertThatThrownBy(() -> reader.read(token(claims))).isInstanceOf(GoogleSignInException.class);
    }

    @Test
    void tokenAuthorizedForAnotherPartyIsRefused() {
        Map<String, Object> claims = claims();
        claims.put("azp", "another-client");

        assertThatThrownBy(() -> reader.read(token(claims))).isInstanceOf(GoogleSignInException.class);
    }

    @Test
    void tokenFromAnotherIssuerIsRefused() {
        Map<String, Object> claims = claims();
        claims.put("iss", "https://evil.example.test");

        assertThatThrownBy(() -> reader.read(token(claims))).isInstanceOf(GoogleSignInException.class);
    }

    @Test
    void expiredTokenIsRefused() {
        Map<String, Object> claims = claims();
        claims.put("exp", NOW.getEpochSecond());

        assertThatThrownBy(() -> reader.read(token(claims))).isInstanceOf(GoogleSignInException.class);
    }

    @Test
    void unconfirmedEmailIsRefused() {
        Map<String, Object> claims = claims();
        claims.put("email_verified", false);

        assertThatThrownBy(() -> reader.read(token(claims))).isInstanceOf(GoogleSignInException.class);
    }

    @Test
    void tokenWithoutSubjectIsRefused() {
        Map<String, Object> claims = claims();
        claims.remove("sub");

        assertThatThrownBy(() -> reader.read(token(claims))).isInstanceOf(GoogleSignInException.class);
    }

    @Test
    void malformedTokenIsRefused() {
        assertThatThrownBy(() -> reader.read("not-a-jwt")).isInstanceOf(GoogleSignInException.class);
        assertThatThrownBy(() -> reader.read("a.%%%.c")).isInstanceOf(GoogleSignInException.class);
        assertThatThrownBy(() -> reader.read(null)).isInstanceOf(GoogleSignInException.class);
    }

    @Test
    void pictureThatIsNotHttpsIsDropped() {
        Map<String, Object> claims = claims();
        claims.put("picture", "http://lh3.googleusercontent.com/a/foto");

        assertThat(reader.read(token(claims)).pictureUrl()).isNull();
    }

    @Test
    void verifiedFlagSentAsTextIsAccepted() {
        Map<String, Object> claims = claims();
        claims.put("email_verified", "true");
        claims.remove("azp");
        claims.remove("name");

        GoogleIdentity identity = reader.read(token(claims));

        assertThat(identity.email()).isEqualTo("pessoa@gmail.com");
        assertThat(identity.name()).isNull();
    }

    private static Map<String, Object> claims() {
        Map<String, Object> claims = new LinkedHashMap<>();

        claims.put("iss", "https://accounts.google.com");
        claims.put("aud", CLIENT_ID);
        claims.put("azp", CLIENT_ID);
        claims.put("sub", "1234567890");
        claims.put("email", "pessoa@gmail.com");
        claims.put("email_verified", true);
        claims.put("name", "Pessoa do Google");
        claims.put("picture", "https://lh3.googleusercontent.com/a/foto");
        claims.put("exp", NOW.plus(Duration.ofHours(1)).getEpochSecond());

        return claims;
    }

    private String token(Map<String, Object> claims) {
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String header = encoder.encodeToString("{\"alg\":\"RS256\"}".getBytes(StandardCharsets.UTF_8));
        String payload = encoder.encodeToString(json.writeValueAsBytes(claims));

        return header + "." + payload + ".assinatura";
    }

    private static GoogleSignInProperties properties() {
        return new GoogleSignInProperties(
            CLIENT_ID,
            "client-secret",
            "",
            URI.create("https://accounts.google.com/o/oauth2/v2/auth"),
            URI.create("https://oauth2.googleapis.com/token"),
            Duration.ofMinutes(10),
            Duration.ofSeconds(5),
            Duration.ofSeconds(10));
    }
}

package br.com.supermercados.prices.auth.google;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;

import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

// O id_token chega direto do endpoint de token do Google por HTTPS, então a conferência de TLS vale como a da
// assinatura (OpenID Connect Core 3.1.3.7); aqui conferimos emissor, público, validade e o e-mail confirmado.
@Component
class GoogleIdTokenReader {

    private static final Set<String> ISSUERS = Set.of("https://accounts.google.com", "accounts.google.com");
    private static final int MAX_PICTURE_URL_LENGTH = 2048;

    private final GoogleSignInProperties properties;
    private final ObjectMapper json;
    private final Clock clock;

    GoogleIdTokenReader(GoogleSignInProperties properties, ObjectMapper json, Clock clock) {
        this.properties = properties;
        this.json = json;
        this.clock = clock;
    }

    GoogleIdentity read(String idToken) {
        JsonNode claims = claims(idToken);

        requireIssuer(claims);
        requireAudience(claims);
        requireNotExpired(claims);

        String subject = requiredText(claims, "sub");
        String email = requiredText(claims, "email");

        if (!isTrue(claims.path("email_verified"))) {throw new GoogleSignInException("e-mail não confirmado no Google");}

        return new GoogleIdentity(
            subject,
            email,
            optionalText(claims, "name"),
            pictureUrl(optionalText(claims, "picture")));
    }

    private JsonNode claims(String idToken) {
        String[] parts = idToken == null ? new String[0] : idToken.split("\\.");

        if (parts.length != 3) {throw new GoogleSignInException("id_token malformado");}

        try {
            byte[] payload = Base64.getUrlDecoder().decode(parts[1]);

            return json.readTree(new String(payload, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException | JacksonException exception) {
            throw new GoogleSignInException("id_token ilegível");
        }
    }

    private static void requireIssuer(JsonNode claims) {
        if (!ISSUERS.contains(String.valueOf(optionalText(claims, "iss")))) {throw new GoogleSignInException("emissor inválido");}
    }

    private void requireAudience(JsonNode claims) {
        String audience = optionalText(claims, "aud");
        String authorizedParty = claims.has("azp") ? optionalText(claims, "azp") : properties.clientId();

        if (!properties.clientId().equals(audience) || !properties.clientId().equals(authorizedParty)) {
            throw new GoogleSignInException("id_token de outro cliente");
        }
    }

    private void requireNotExpired(JsonNode claims) {
        JsonNode expiration = claims.path("exp");

        if (!expiration.canConvertToLong()) {throw new GoogleSignInException("id_token sem validade");}

        if (!Instant.ofEpochSecond(expiration.asLong()).isAfter(clock.instant())) {
            throw new GoogleSignInException("id_token vencido");
        }
    }

    private static boolean isTrue(JsonNode value) {
        return value.isBoolean() ? value.asBoolean() : value.isString() && "true".equals(value.asString());
    }

    private static String requiredText(JsonNode claims, String name) {
        String value = optionalText(claims, name);

        if (value == null) {throw new GoogleSignInException("id_token sem " + name);}

        return value;
    }

    private static String optionalText(JsonNode claims, String name) {
        JsonNode value = claims.path(name);

        if (!value.isString() || value.asString().isBlank()) {return null;}

        return value.asString().strip();
    }

    private static String pictureUrl(String url) {
        if (url == null || url.length() > MAX_PICTURE_URL_LENGTH) {return null;}

        try {
            URI uri = URI.create(url);

            return "https".equals(uri.getScheme()) && uri.getHost() != null ? url : null;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}

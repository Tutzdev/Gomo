package br.com.supermercados.prices.auth.google;

import java.net.URI;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.auth.google")
public record GoogleSignInProperties(
        @DefaultValue("") String clientId,
        @DefaultValue("") String clientSecret,
        @DefaultValue("") String redirectUri,
        @DefaultValue("https://accounts.google.com/o/oauth2/v2/auth") URI authorizationUri,
        @DefaultValue("https://oauth2.googleapis.com/token") URI tokenUri,
        @DefaultValue("PT10M") Duration stateTtl,
        @DefaultValue("PT5S") Duration connectTimeout,
        @DefaultValue("PT10S") Duration requestTimeout) {

    public GoogleSignInProperties {
        clientId = clientId.strip();
        clientSecret = clientSecret.strip();
        redirectUri = redirectUri.strip();
    }

    public boolean enabled() {
        return !clientId.isEmpty() && !clientSecret.isEmpty();
    }
}

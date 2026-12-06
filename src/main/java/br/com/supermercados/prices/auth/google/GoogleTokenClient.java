package br.com.supermercados.prices.auth.google;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
class GoogleTokenClient implements GoogleTokenExchange {

    private final GoogleSignInProperties properties;
    private final GoogleIdTokenReader idTokens;
    private final ObjectMapper json;
    private final HttpClient client;

    GoogleTokenClient(GoogleSignInProperties properties, GoogleIdTokenReader idTokens, ObjectMapper json) {
        this.properties = properties;
        this.idTokens = idTokens;
        this.json = json;
        this.client = HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build();
    }

    @Override
    public GoogleIdentity exchange(String code, String codeVerifier, String redirectUri) {
        Map<String, String> form = new LinkedHashMap<>();

        form.put("grant_type", "authorization_code");
        form.put("code", code);
        form.put("code_verifier", codeVerifier);
        form.put("redirect_uri", redirectUri);
        form.put("client_id", properties.clientId());
        form.put("client_secret", properties.clientSecret());

        HttpRequest request = HttpRequest.newBuilder(properties.tokenUri())
                .timeout(properties.requestTimeout())
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(FormEncoding.of(form)))
                .build();

        HttpResponse<String> response = send(request);

        if (response.statusCode() != 200) {throw new GoogleSignInException("token HTTP " + response.statusCode());}

        return idTokens.read(idToken(response.body()));
    }

    private String idToken(String body) {
        try {
            return json.readTree(body).path("id_token").asString("");
        } catch (JacksonException exception) {
            throw new GoogleSignInException("resposta de token ilegível");
        }
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException exception) {
            throw new GoogleSignInException("Google sem resposta: " + exception.getClass().getSimpleName());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new GoogleSignInException("troca de código interrompida");
        }
    }
}

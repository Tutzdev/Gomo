package br.com.supermercados.prices.auth.google;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.com.supermercados.prices.auth.AbuseProtectionService;
import br.com.supermercados.prices.auth.SecureTokenValues;
import br.com.supermercados.prices.auth.SessionCookies;
import br.com.supermercados.prices.auth.TokenService;
import br.com.supermercados.prices.common.ApiException;

@RestController
@RequestMapping(GoogleSignInCookie.PATH)
class GoogleSignInController {

    static final String FAILED = "/entrar?erro=google";
    static final String CANCELLED = "/entrar?erro=google-cancelado";

    private static final Logger log = LoggerFactory.getLogger(GoogleSignInController.class);

    private static final String CALLBACK = GoogleSignInCookie.PATH + "/callback";
    private static final String SCOPES = "openid email profile";

    private final GoogleSignInProperties properties;
    private final GoogleSignInCookie pendingSignIns;
    private final GoogleTokenExchange tokenExchange;
    private final GoogleAccountService accounts;
    private final AbuseProtectionService abuseProtection;
    private final TokenService tokens;
    private final SessionCookies sessions;
    private final String siteUrl;

    GoogleSignInController(
        GoogleSignInProperties properties,
        GoogleSignInCookie pendingSignIns,
        GoogleTokenExchange tokenExchange,
        GoogleAccountService accounts,
        AbuseProtectionService abuseProtection,
        TokenService tokens,
        SessionCookies sessions,
        @Value("${app.site-url:}") String siteUrl) {

        this.properties = properties;
        this.pendingSignIns = pendingSignIns;
        this.tokenExchange = tokenExchange;
        this.accounts = accounts;
        this.abuseProtection = abuseProtection;
        this.tokens = tokens;
        this.sessions = sessions;
        this.siteUrl = withoutTrailingSlash(siteUrl);
    }

    record ConfigResponse(boolean enabled) {}

    @GetMapping("/config")
    ResponseEntity<ConfigResponse> config() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(new ConfigResponse(properties.enabled()));
    }

    @GetMapping("/start")
    ResponseEntity<Void> start(
        @RequestParam(required = false) String next,
        HttpServletRequest request,
        HttpServletResponse response) {

        if (!properties.enabled()) {return redirect(FAILED);}

        try {
            abuseProtection.checkGoogleSignIn(request.getRemoteAddr());
        } catch (ApiException exception) {
            return redirect(FAILED);
        }

        GoogleSignInCookie.Pending pending = new GoogleSignInCookie.Pending(
            SecureTokenValues.random(),
            SecureTokenValues.random(),
            NextPath.sanitize(next));

        pendingSignIns.write(response, pending);

        return redirectTo(authorizationUri(pending, redirectUri()));
    }

    @GetMapping("/callback")
    ResponseEntity<Void> callback(
        @RequestParam(required = false) String code,
        @RequestParam(required = false) String state,
        @RequestParam(required = false) String error,
        HttpServletRequest request,
        HttpServletResponse response) {

        pendingSignIns.clear(response);

        if (error != null) {return redirect("access_denied".equals(error) ? CANCELLED : FAILED);}

        try {
            String next = signIn(code, state, request, response);

            return redirect(next);
        } catch (GoogleSignInException | ApiException exception) {
            log.warn("Google sign-in refused: {}", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            log.warn("Google sign-in conflicted with another account");
        }

        return redirect(FAILED);
    }

    private String signIn(
        String code,
        String state,
        HttpServletRequest request,
        HttpServletResponse response) {

        if (!properties.enabled()) {throw new GoogleSignInException("login com Google desligado");}

        abuseProtection.checkGoogleSignIn(request.getRemoteAddr());

        GoogleSignInCookie.Pending pending = pendingSignIns.read(request)
                .filter(found -> sameValue(found.state(), state))
                .orElseThrow(() -> new GoogleSignInException("state ausente ou diferente"));

        if (code == null || code.isBlank()) {throw new GoogleSignInException("callback sem code");}

        GoogleIdentity identity = tokenExchange.exchange(code, pending.codeVerifier(), redirectUri());
        UUID userId = accounts.signIn(identity);

        sessions.write(response, tokens.issue(userId));

        return pending.next();
    }

    private URI authorizationUri(GoogleSignInCookie.Pending pending, String redirectUri) {
        Map<String, String> query = new LinkedHashMap<>();

        query.put("client_id", properties.clientId());
        query.put("redirect_uri", redirectUri);
        query.put("response_type", "code");
        query.put("scope", SCOPES);
        query.put("state", pending.state());
        query.put("code_challenge", codeChallenge(pending.codeVerifier()));
        query.put("code_challenge_method", "S256");
        query.put("prompt", "select_account");

        return URI.create(properties.authorizationUri() + "?" + FormEncoding.of(query));
    }

    private String redirectUri() {
        if (!properties.redirectUri().isEmpty()) {return properties.redirectUri();}

        return ServletUriComponentsBuilder.fromCurrentContextPath().path(CALLBACK).toUriString();
    }

    private ResponseEntity<Void> redirect(String sitePath) {
        return redirectTo(URI.create(siteUrl + sitePath));
    }

    private static ResponseEntity<Void> redirectTo(URI location) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(location)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    static String codeChallenge(String codeVerifier) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("The Java runtime must support SHA-256", exception);
        }
    }

    private static boolean sameValue(String expected, String received) {
        if (received == null) {return false;}

        return MessageDigest.isEqual(
            expected.getBytes(StandardCharsets.UTF_8),
            received.getBytes(StandardCharsets.UTF_8));
    }

    private static String withoutTrailingSlash(String url) {
        String stripped = url == null ? "" : url.strip();

        return stripped.endsWith("/") ? stripped.substring(0, stripped.length() - 1) : stripped;
    }
}

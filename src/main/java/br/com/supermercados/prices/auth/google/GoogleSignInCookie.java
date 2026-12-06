package br.com.supermercados.prices.auth.google;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
class GoogleSignInCookie {

    static final String PATH = "/api/v1/auth/google";

    private static final String SECURE_NAME = "__Secure-gomo_google";
    private static final String LOCAL_NAME = "gomo_google";

    private final boolean secure;
    private final String name;
    private final Duration ttl;

    GoogleSignInCookie(@Value("${app.auth.cookie.secure:true}") boolean secure, GoogleSignInProperties properties) {
        this.secure = secure;
        this.name = secure ? SECURE_NAME : LOCAL_NAME;
        this.ttl = properties.stateTtl();
    }

    record Pending(String state, String codeVerifier, String next) {}

    String name() {
        return name;
    }

    void write(HttpServletResponse response, Pending pending) {
        String value = String.join(
            ".",
            pending.state(),
            pending.codeVerifier(),
            Base64.getUrlEncoder().withoutPadding().encodeToString(pending.next().getBytes(StandardCharsets.UTF_8)));

        response.addHeader(HttpHeaders.SET_COOKIE, cookie(value, ttl));
    }

    Optional<Pending> read(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {return Optional.empty();}

        return Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .flatMap(GoogleSignInCookie::parse);
    }

    void clear(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO));
    }

    private static Optional<Pending> parse(String value) {
        String[] parts = value == null ? new String[0] : value.split("\\.", -1);

        if (parts.length != 3 || parts[0].isEmpty() || parts[1].isEmpty()) {return Optional.empty();}

        try {
            String next = new String(Base64.getUrlDecoder().decode(parts[2]), StandardCharsets.UTF_8);

            return Optional.of(new Pending(parts[0], parts[1], NextPath.sanitize(next)));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private String cookie(String value, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path(PATH)
                .maxAge(maxAge)
                .build()
                .toString();
    }
}

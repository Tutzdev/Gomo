package br.com.supermercados.prices.auth.google;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class NextPathTest {

    @Test
    void pathOnTheSiteKeepsItsQuery() {
        assertThat(NextPath.sanitize("/entrar?via=google&depois=/app")).isEqualTo("/entrar?via=google&depois=/app");
        assertThat(NextPath.sanitize("/app/listas")).isEqualTo("/app/listas");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
        "//evil.example.test",
        "/\\evil.example.test",
        "https://evil.example.test/app",
        "app",
        "javascript:alert(1)",
        "/app\r\nSet-Cookie: x=1",
        "/app lista",
        "/app\"><script>"
    })
    void anythingElseFallsBackToTheApp(String next) {
        assertThat(NextPath.sanitize(next)).isEqualTo(NextPath.DEFAULT);
    }

    @Test
    void veryLongPathFallsBackToTheApp() {
        assertThat(NextPath.sanitize("/" + "a".repeat(600))).isEqualTo(NextPath.DEFAULT);
    }
}

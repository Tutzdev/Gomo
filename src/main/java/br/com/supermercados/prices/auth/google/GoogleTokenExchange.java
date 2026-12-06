package br.com.supermercados.prices.auth.google;

public interface GoogleTokenExchange {

    GoogleIdentity exchange(String code, String codeVerifier, String redirectUri);
}

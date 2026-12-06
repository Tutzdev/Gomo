package br.com.supermercados.prices.auth.google;

public record GoogleIdentity(
        String subject,
        String email,
        String name,
        String pictureUrl) {}

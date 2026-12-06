package br.com.supermercados.prices.auth.google;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GoogleSignInProperties.class)
class GoogleSignInConfiguration {}

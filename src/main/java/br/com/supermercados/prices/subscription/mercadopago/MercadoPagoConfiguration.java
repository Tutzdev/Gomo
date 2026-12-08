package br.com.supermercados.prices.subscription.mercadopago;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MercadoPagoProperties.class)
class MercadoPagoConfiguration {}

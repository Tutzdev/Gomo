package br.com.supermercados.prices.basicitem;

import java.math.BigDecimal;

public record BasicItemMatch(BasicItem item, BigDecimal packageAmount) {}

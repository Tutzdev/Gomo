package br.com.supermercados.prices.subscription.mercadopago;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import br.com.supermercados.prices.subscription.BillingCycle;

@ConfigurationProperties("app.billing.mercadopago")
public class MercadoPagoProperties {

    private boolean enabled;
    private URI apiUrl = URI.create("https://api.mercadopago.com");
    private String accessToken = "";
    private URI siteUrl;
    private boolean liveMode = true;
    private BigDecimal monthlyPrice = new BigDecimal("14.90");
    private BigDecimal annualPrice = new BigDecimal("119.88");
    private String receiverName = "";
    private Duration connectTimeout = Duration.ofSeconds(10);
    private Duration requestTimeout = Duration.ofSeconds(20);

    void validate() {
        if (!enabled) {return;}

        List<String> missing = new ArrayList<>();

        if (accessToken.isBlank()) {missing.add("MERCADOPAGO_ACCESS_TOKEN");}

        if (siteUrl == null) {missing.add("MERCADOPAGO_SITE_URL");}

        if (!missing.isEmpty()) {
            throw new IllegalStateException("Mercado Pago habilitado sem " + String.join(", ", missing));
        }

        if (!"https".equals(siteUrl.getScheme())) {
            throw new IllegalStateException("MERCADOPAGO_SITE_URL precisa de HTTPS para receber os avisos de pagamento");
        }

        if (!"https".equals(apiUrl.getScheme()) && !"127.0.0.1".equals(apiUrl.getHost())) {
            throw new IllegalStateException("A API do Mercado Pago precisa de HTTPS");
        }

        if (monthlyPrice.signum() <= 0 || annualPrice.signum() <= 0) {
            throw new IllegalStateException("Os preços do Premium precisam ser positivos");
        }
    }

    BigDecimal price(BillingCycle cycle) {
        return cycle == BillingCycle.ANNUAL ? annualPrice : monthlyPrice;
    }

    boolean isPlanPrice(BigDecimal amount) {
        return amount != null && (amount.compareTo(monthlyPrice) == 0 || amount.compareTo(annualPrice) == 0);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public URI getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(URI apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken == null ? "" : accessToken.strip();
    }

    public URI getSiteUrl() {
        return siteUrl;
    }

    public void setSiteUrl(URI siteUrl) {
        this.siteUrl = siteUrl;
    }

    public boolean isLiveMode() {
        return liveMode;
    }

    public void setLiveMode(boolean liveMode) {
        this.liveMode = liveMode;
    }

    public BigDecimal getMonthlyPrice() {
        return monthlyPrice;
    }

    public void setMonthlyPrice(BigDecimal monthlyPrice) {
        this.monthlyPrice = monthlyPrice;
    }

    public BigDecimal getAnnualPrice() {
        return annualPrice;
    }

    public void setAnnualPrice(BigDecimal annualPrice) {
        this.annualPrice = annualPrice;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName == null ? "" : receiverName.strip();
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getRequestTimeout() {
        return requestTimeout;
    }

    public void setRequestTimeout(Duration requestTimeout) {
        this.requestTimeout = requestTimeout;
    }
}

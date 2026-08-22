package com.aifinancial.research.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Security security,
        Storage storage,
        Cors cors,
        Market market
) {

    public record Security(String jwtSecret, long jwtExpirationMs) {
    }

    public record Storage(String documentsPath) {
    }

    public record Cors(String allowedOrigins) {
    }

    public record Market(
            String chartBaseUrl,
            String quoteSummaryBaseUrl,
            String userAgent,
            int connectTimeoutMs,
            int readTimeoutMs
    ) {
    }
}

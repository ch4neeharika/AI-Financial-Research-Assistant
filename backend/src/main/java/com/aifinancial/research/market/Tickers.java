package com.aifinancial.research.market;

import com.aifinancial.research.exception.BusinessException;
import java.util.Locale;
import java.util.Set;

public final class Tickers {

    public static final String PATTERN = "^[A-Za-z0-9][A-Za-z0-9.\\-]{0,9}$";

    public static final Set<String> HISTORY_PERIODS = Set.of(
            "1d", "5d", "1mo", "3mo", "6mo", "1y", "2y", "5y", "10y", "ytd", "max"
    );

    private Tickers() {
    }

    public static String normalize(String ticker) {
        if (ticker == null || ticker.isBlank()) {
            throw new BusinessException("Ticker is required");
        }
        String normalized = ticker.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches(PATTERN)) {
            throw new BusinessException("Invalid ticker symbol");
        }
        return normalized;
    }

    public static String normalizePeriod(String period) {
        String normalized = period == null || period.isBlank() ? "1y" : period.trim().toLowerCase(Locale.ROOT);
        if (!HISTORY_PERIODS.contains(normalized)) {
            throw new BusinessException("Invalid history period. Allowed values: " + String.join(", ", HISTORY_PERIODS));
        }
        return normalized;
    }
}

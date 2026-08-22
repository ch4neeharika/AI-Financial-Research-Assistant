package com.aifinancial.research.dto.market;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record KeyMetrics(
        BigDecimal trailingPE,
        BigDecimal forwardPE,
        BigDecimal eps,
        BigDecimal profitMargin,
        BigDecimal operatingMargin,
        BigDecimal returnOnEquity,
        BigDecimal returnOnAssets,
        BigDecimal revenueGrowth,
        BigDecimal debtToEquity,
        BigDecimal freeCashFlow,
        BigDecimal dividendYield,
        BigDecimal beta
) {
}

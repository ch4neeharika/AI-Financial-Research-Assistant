package com.aifinancial.research.dto.market;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record StockQuote(
        String ticker,
        BigDecimal currentPrice,
        BigDecimal previousClose,
        BigDecimal dayHigh,
        BigDecimal dayLow,
        BigDecimal fiftyTwoWeekHigh,
        BigDecimal fiftyTwoWeekLow
) {
}

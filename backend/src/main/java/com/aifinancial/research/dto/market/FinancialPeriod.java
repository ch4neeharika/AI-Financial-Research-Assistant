package com.aifinancial.research.dto.market;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FinancialPeriod(
        LocalDate periodEnd,
        Map<String, BigDecimal> lineItems
) {
}

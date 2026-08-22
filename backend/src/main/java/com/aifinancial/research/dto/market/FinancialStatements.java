package com.aifinancial.research.dto.market;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FinancialStatements(
        String ticker,
        List<FinancialPeriod> incomeStatement,
        List<FinancialPeriod> balanceSheet,
        List<FinancialPeriod> cashFlow,
        KeyMetrics keyMetrics
) {
}

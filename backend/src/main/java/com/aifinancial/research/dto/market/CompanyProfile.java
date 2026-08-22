package com.aifinancial.research.dto.market;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CompanyProfile(
        String ticker,
        String companyName,
        String sector,
        String industry,
        String description,
        BigDecimal marketCap,
        String currency,
        String exchange
) {
}

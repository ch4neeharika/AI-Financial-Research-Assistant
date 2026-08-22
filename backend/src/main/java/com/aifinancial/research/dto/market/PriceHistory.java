package com.aifinancial.research.dto.market;

import java.util.List;

public record PriceHistory(
        String ticker,
        String period,
        List<PriceBar> prices
) {
}

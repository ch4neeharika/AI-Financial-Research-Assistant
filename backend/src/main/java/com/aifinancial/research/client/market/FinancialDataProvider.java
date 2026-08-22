package com.aifinancial.research.client.market;

import com.aifinancial.research.dto.market.CompanyProfile;
import com.aifinancial.research.dto.market.FinancialStatements;
import com.aifinancial.research.dto.market.PriceHistory;
import com.aifinancial.research.dto.market.StockQuote;

public interface FinancialDataProvider {

    CompanyProfile getCompanyProfile(String ticker);

    StockQuote getQuote(String ticker);

    FinancialStatements getFinancials(String ticker);

    PriceHistory getHistory(String ticker, String period);
}

package com.aifinancial.research.service.impl;

import com.aifinancial.research.client.market.FinancialDataProvider;
import com.aifinancial.research.dto.market.CompanyProfile;
import com.aifinancial.research.dto.market.FinancialStatements;
import com.aifinancial.research.dto.market.PriceHistory;
import com.aifinancial.research.dto.market.StockQuote;
import com.aifinancial.research.exception.ExternalProviderException;
import com.aifinancial.research.exception.ResourceNotFoundException;
import com.aifinancial.research.market.Tickers;
import com.aifinancial.research.service.FinancialDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinancialDataServiceImpl implements FinancialDataService {

    private final FinancialDataProvider financialDataProvider;

    @Override
    public CompanyProfile getCompanyProfile(String ticker) {
        String symbol = Tickers.normalize(ticker);
        log.info("Fetching company profile ticker={}", symbol);
        return invoke(() -> financialDataProvider.getCompanyProfile(symbol), symbol, "profile");
    }

    @Override
    public StockQuote getQuote(String ticker) {
        String symbol = Tickers.normalize(ticker);
        log.info("Fetching stock quote ticker={}", symbol);
        return invoke(() -> financialDataProvider.getQuote(symbol), symbol, "quote");
    }

    @Override
    public FinancialStatements getFinancials(String ticker) {
        String symbol = Tickers.normalize(ticker);
        log.info("Fetching financial statements ticker={}", symbol);
        return invoke(() -> financialDataProvider.getFinancials(symbol), symbol, "financials");
    }

    @Override
    public PriceHistory getHistory(String ticker, String period) {
        String symbol = Tickers.normalize(ticker);
        String range = Tickers.normalizePeriod(period);
        log.info("Fetching price history ticker={} period={}", symbol, range);
        return invoke(() -> financialDataProvider.getHistory(symbol, range), symbol, "history");
    }

    private <T> T invoke(ProviderCall<T> call, String ticker, String dataset) {
        try {
            return call.execute();
        } catch (ResourceNotFoundException ex) {
            log.warn("Market data missing ticker={} dataset={}", ticker, dataset);
            throw ex;
        } catch (ExternalProviderException ex) {
            log.error("Market data provider failure ticker={} dataset={}", ticker, dataset);
            throw ex;
        }
    }

    @FunctionalInterface
    private interface ProviderCall<T> {
        T execute();
    }
}

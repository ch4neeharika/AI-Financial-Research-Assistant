package com.aifinancial.research.client.market.yahoo;

import com.aifinancial.research.client.market.FinancialDataProvider;
import com.aifinancial.research.config.AppProperties;
import com.aifinancial.research.dto.market.CompanyProfile;
import com.aifinancial.research.dto.market.FinancialStatements;
import com.aifinancial.research.dto.market.PriceHistory;
import com.aifinancial.research.dto.market.StockQuote;
import com.aifinancial.research.exception.ExternalProviderException;
import com.aifinancial.research.exception.ResourceNotFoundException;
import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
@RequiredArgsConstructor
public class YahooFinanceDataProvider implements FinancialDataProvider {

    static final String QUOTE_SUMMARY_MODULES = String.join(",",
            "assetProfile",
            "price",
            "summaryDetail",
            "defaultKeyStatistics",
            "financialData",
            "incomeStatementHistory",
            "balanceSheetHistory",
            "cashflowStatementHistory"
    );

    private final RestClient marketDataRestClient;
    private final AppProperties appProperties;

    @Override
    public CompanyProfile getCompanyProfile(String ticker) {
        JsonNode summary = fetchQuoteSummary(ticker);
        CompanyProfile profile = YahooFinanceResponseMapper.toCompanyProfile(ticker, summary);
        if (profile.companyName() == null && profile.sector() == null && profile.marketCap() == null) {
            throw new ResourceNotFoundException("No company profile found for ticker " + ticker);
        }
        return profile;
    }

    @Override
    public StockQuote getQuote(String ticker) {
        JsonNode chart = fetchChart(ticker, "5d");
        StockQuote quote = YahooFinanceResponseMapper.toQuote(ticker, chart);
        if (quote.currentPrice() == null && quote.previousClose() == null) {
            throw new ResourceNotFoundException("No quote found for ticker " + ticker);
        }
        return quote;
    }

    @Override
    public FinancialStatements getFinancials(String ticker) {
        JsonNode summary = fetchQuoteSummary(ticker);
        FinancialStatements statements = YahooFinanceResponseMapper.toFinancials(ticker, summary);
        if (statements.incomeStatement().isEmpty()
                && statements.balanceSheet().isEmpty()
                && statements.cashFlow().isEmpty()) {
            throw new ResourceNotFoundException("No financial statements found for ticker " + ticker);
        }
        return statements;
    }

    @Override
    public PriceHistory getHistory(String ticker, String period) {
        JsonNode chart = fetchChart(ticker, period);
        PriceHistory history = YahooFinanceResponseMapper.toHistory(ticker, period, chart);
        if (history.prices().isEmpty()) {
            throw new ResourceNotFoundException("No price history found for ticker " + ticker);
        }
        return history;
    }

    private JsonNode fetchQuoteSummary(String ticker) {
        URI uri = UriComponentsBuilder
                .fromUriString(appProperties.market().quoteSummaryBaseUrl() + "/v10/finance/quoteSummary/{ticker}")
                .queryParam("modules", QUOTE_SUMMARY_MODULES)
                .queryParam("formatted", "false")
                .buildAndExpand(ticker)
                .encode()
                .toUri();
        JsonNode body = get(uri, ticker);
        if (YahooFinanceResponseMapper.isQuoteSummaryMissing(body)) {
            throw new ResourceNotFoundException("Unknown ticker " + ticker);
        }
        return YahooFinanceResponseMapper.quoteSummaryResult(body);
    }

    private JsonNode fetchChart(String ticker, String period) {
        URI uri = UriComponentsBuilder
                .fromUriString(appProperties.market().chartBaseUrl() + "/v8/finance/chart/{ticker}")
                .queryParam("range", period)
                .queryParam("interval", "1d")
                .buildAndExpand(ticker)
                .encode()
                .toUri();
        JsonNode body = get(uri, ticker);
        if (YahooFinanceResponseMapper.isChartMissing(body)) {
            throw new ResourceNotFoundException("Unknown ticker " + ticker);
        }
        return YahooFinanceResponseMapper.chartResult(body);
    }

    private JsonNode get(URI uri, String ticker) {
        try {
            JsonNode body = marketDataRestClient.get()
                    .uri(uri)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        if (response.getStatusCode().value() == 404) {
                            throw new ResourceNotFoundException("Unknown ticker " + ticker);
                        }
                        throw new ExternalProviderException(providerError(response.getStatusCode().value()));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                        throw new ExternalProviderException(providerError(response.getStatusCode().value()));
                    })
                    .body(JsonNode.class);
            return Objects.requireNonNull(body, "Empty response from financial data provider");
        } catch (ResourceNotFoundException | ExternalProviderException ex) {
            if (ex instanceof ExternalProviderException) {
                log.error("Market data request failed ticker={} reason={}", ticker, ex.getMessage());
            } else {
                log.warn("Market data not found ticker={}", ticker);
            }
            throw ex;
        } catch (ResourceAccessException ex) {
            log.error("Market data provider unreachable ticker={}", ticker);
            throw new ExternalProviderException("Financial data provider is unreachable", ex);
        } catch (RestClientException | NullPointerException ex) {
            log.error("Market data provider response error ticker={}", ticker);
            throw new ExternalProviderException("Unexpected response from financial data provider", ex);
        }
    }

    private static String providerError(int status) {
        if (status == 429) {
            return "Financial data provider rate limit exceeded";
        }
        return "Financial data provider request failed";
    }
}

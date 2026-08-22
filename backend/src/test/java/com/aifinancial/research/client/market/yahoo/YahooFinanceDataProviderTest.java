package com.aifinancial.research.client.market.yahoo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.aifinancial.research.config.AppProperties;
import com.aifinancial.research.dto.market.CompanyProfile;
import com.aifinancial.research.dto.market.FinancialStatements;
import com.aifinancial.research.dto.market.PriceHistory;
import com.aifinancial.research.dto.market.StockQuote;
import com.aifinancial.research.exception.ExternalProviderException;
import com.aifinancial.research.exception.ResourceNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class YahooFinanceDataProviderTest {

    private MockRestServiceServer server;
    private YahooFinanceDataProvider provider;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        provider = new YahooFinanceDataProvider(builder.build(), testProperties());
    }

    @Test
    void getCompanyProfile_validTicker() {
        server.expect(requestTo(org.hamcrest.Matchers.containsString("/v10/finance/quoteSummary/AAPL")))
                .andRespond(withSuccess(fixture("yahoo/quote-summary-aapl.json"), MediaType.APPLICATION_JSON));

        CompanyProfile profile = provider.getCompanyProfile("AAPL");

        assertThat(profile.ticker()).isEqualTo("AAPL");
        assertThat(profile.companyName()).isEqualTo("Apple Inc.");
        assertThat(profile.sector()).isEqualTo("Technology");
        assertThat(profile.marketCap()).isEqualByComparingTo("3400000000000");
        server.verify();
    }

    @Test
    void getQuote_validTicker() {
        server.expect(requestTo(org.hamcrest.Matchers.containsString("/v8/finance/chart/AAPL")))
                .andRespond(withSuccess(fixture("yahoo/chart-aapl.json"), MediaType.APPLICATION_JSON));

        StockQuote quote = provider.getQuote("AAPL");

        assertThat(quote.currentPrice()).isEqualByComparingTo("227.52");
        assertThat(quote.fiftyTwoWeekHigh()).isEqualByComparingTo("260.1");
        server.verify();
    }

    @Test
    void getHistory_validTicker() {
        server.expect(requestTo(org.hamcrest.Matchers.containsString("range=1y")))
                .andRespond(withSuccess(fixture("yahoo/chart-aapl.json"), MediaType.APPLICATION_JSON));

        PriceHistory history = provider.getHistory("AAPL", "1y");

        assertThat(history.prices()).hasSize(2);
        assertThat(history.prices().getLast().close()).isEqualByComparingTo("227.52");
        server.verify();
    }

    @Test
    void getFinancials_validTicker() {
        server.expect(requestTo(org.hamcrest.Matchers.containsString("/v10/finance/quoteSummary/AAPL")))
                .andRespond(withSuccess(fixture("yahoo/quote-summary-aapl.json"), MediaType.APPLICATION_JSON));

        FinancialStatements statements = provider.getFinancials("AAPL");

        assertThat(statements.incomeStatement()).hasSize(1);
        assertThat(statements.balanceSheet()).hasSize(1);
        assertThat(statements.cashFlow()).hasSize(1);
        assertThat(statements.incomeStatement().getFirst().lineItems()).containsKey("netIncome");
        assertThat(statements.keyMetrics().trailingPE()).isEqualByComparingTo("32.1");
        server.verify();
    }

    @Test
    void getCompanyProfile_unknownTicker() {
        server.expect(requestTo(org.hamcrest.Matchers.containsString("/v10/finance/quoteSummary/BADTICK")))
                .andRespond(withSuccess(fixture("yahoo/quote-summary-not-found.json"), MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> provider.getCompanyProfile("BADTICK"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("BADTICK");
        server.verify();
    }

    @Test
    void getHistory_unknownTicker() {
        server.expect(requestTo(org.hamcrest.Matchers.containsString("/v8/finance/chart/BADTICK")))
                .andRespond(withSuccess(fixture("yahoo/chart-not-found.json"), MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> provider.getHistory("BADTICK", "1y"))
                .isInstanceOf(ResourceNotFoundException.class);
        server.verify();
    }

    @Test
    void getQuote_providerFailure() {
        server.expect(requestTo(org.hamcrest.Matchers.containsString("/v8/finance/chart/AAPL")))
                .andRespond(withServerError());

        assertThatThrownBy(() -> provider.getQuote("AAPL"))
                .isInstanceOf(ExternalProviderException.class)
                .hasMessage("Financial data provider request failed");
        server.verify();
    }

    private static AppProperties testProperties() {
        return new AppProperties(
                new AppProperties.Security("test-secret-key-which-is-at-least-256-bits-long-for-hs256", 3600000),
                new AppProperties.Storage("./uploads"),
                new AppProperties.Cors("http://localhost:5173"),
                new AppProperties.Market(
                        "https://query1.finance.yahoo.com",
                        "https://query2.finance.yahoo.com",
                        "test-agent",
                        1000,
                        2000
                )
        );
    }

    private static String fixture(String path) {
        try (InputStream input = YahooFinanceDataProviderTest.class.getClassLoader().getResourceAsStream(path)) {
            if (input == null) {
                throw new IllegalStateException("Missing test fixture " + path);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }
}

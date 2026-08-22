package com.aifinancial.research.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aifinancial.research.client.market.FinancialDataProvider;
import com.aifinancial.research.dto.market.CompanyProfile;
import com.aifinancial.research.dto.market.FinancialPeriod;
import com.aifinancial.research.dto.market.FinancialStatements;
import com.aifinancial.research.dto.market.KeyMetrics;
import com.aifinancial.research.dto.market.PriceBar;
import com.aifinancial.research.dto.market.PriceHistory;
import com.aifinancial.research.dto.market.StockQuote;
import com.aifinancial.research.exception.BusinessException;
import com.aifinancial.research.exception.ExternalProviderException;
import com.aifinancial.research.exception.ResourceNotFoundException;
import com.aifinancial.research.service.impl.FinancialDataServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FinancialDataServiceTest {

    @Mock
    private FinancialDataProvider financialDataProvider;

    private FinancialDataService financialDataService;

    @BeforeEach
    void setUp() {
        financialDataService = new FinancialDataServiceImpl(financialDataProvider);
    }

    @Test
    void getCompanyProfile_validTicker() {
        CompanyProfile expected = new CompanyProfile(
                "AAPL",
                "Apple Inc.",
                "Technology",
                "Consumer Electronics",
                "Apple designs consumer electronics.",
                new BigDecimal("3400000000000"),
                "USD",
                "NMS"
        );
        when(financialDataProvider.getCompanyProfile("AAPL")).thenReturn(expected);

        CompanyProfile actual = financialDataService.getCompanyProfile("aapl");

        assertThat(actual.ticker()).isEqualTo("AAPL");
        assertThat(actual.companyName()).isEqualTo("Apple Inc.");
        verify(financialDataProvider).getCompanyProfile("AAPL");
    }

    @Test
    void getCompanyProfile_invalidTicker() {
        assertThatThrownBy(() -> financialDataService.getCompanyProfile("!!!"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Invalid ticker symbol");
    }

    @Test
    void getCompanyProfile_unknownTicker() {
        when(financialDataProvider.getCompanyProfile("ZZZZ"))
                .thenThrow(new ResourceNotFoundException("Unknown ticker ZZZZ"));

        assertThatThrownBy(() -> financialDataService.getCompanyProfile("ZZZZ"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getHistory_validTicker() {
        PriceHistory expected = new PriceHistory(
                "AAPL",
                "1y",
                List.of(new PriceBar(LocalDate.of(2024, 8, 18), null, null, null, new BigDecimal("227.52"), 51_000_000L))
        );
        when(financialDataProvider.getHistory("AAPL", "1y")).thenReturn(expected);

        PriceHistory actual = financialDataService.getHistory("AAPL", "1y");

        assertThat(actual.prices()).hasSize(1);
        assertThat(actual.prices().getFirst().close()).isEqualByComparingTo("227.52");
    }

    @Test
    void getHistory_invalidPeriod() {
        assertThatThrownBy(() -> financialDataService.getHistory("AAPL", "decade"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid history period");
    }

    @Test
    void getFinancials_validTicker() {
        FinancialStatements expected = new FinancialStatements(
                "AAPL",
                List.of(new FinancialPeriod(LocalDate.of(2024, 9, 27), Map.of("netIncome", new BigDecimal("93736000000")))),
                List.of(),
                List.of(),
                new KeyMetrics(new BigDecimal("32.1"), null, null, null, null, null, null, null, null, null, null, null)
        );
        when(financialDataProvider.getFinancials("AAPL")).thenReturn(expected);

        FinancialStatements actual = financialDataService.getFinancials("AAPL");

        assertThat(actual.incomeStatement()).hasSize(1);
        assertThat(actual.keyMetrics().trailingPE()).isEqualByComparingTo("32.1");
    }

    @Test
    void getQuote_providerFailureIsSurfaced() {
        when(financialDataProvider.getQuote("AAPL"))
                .thenThrow(new ExternalProviderException("Financial data provider is unreachable"));

        assertThatThrownBy(() -> financialDataService.getQuote("AAPL"))
                .isInstanceOf(ExternalProviderException.class)
                .hasMessage("Financial data provider is unreachable");
    }
}

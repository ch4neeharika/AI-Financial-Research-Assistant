package com.aifinancial.research.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aifinancial.research.dto.market.CompanyProfile;
import com.aifinancial.research.dto.market.FinancialPeriod;
import com.aifinancial.research.dto.market.FinancialStatements;
import com.aifinancial.research.dto.market.KeyMetrics;
import com.aifinancial.research.dto.market.PriceBar;
import com.aifinancial.research.dto.market.PriceHistory;
import com.aifinancial.research.dto.market.StockQuote;
import com.aifinancial.research.exception.BusinessException;
import com.aifinancial.research.exception.ExternalProviderException;
import com.aifinancial.research.exception.GlobalExceptionHandler;
import com.aifinancial.research.exception.ResourceNotFoundException;
import com.aifinancial.research.repository.UserRepository;
import com.aifinancial.research.security.jwt.JwtService;
import com.aifinancial.research.service.FinancialDataService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(
        controllers = FinancialDataController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                UserDetailsServiceAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class FinancialDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FinancialDataService financialDataService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void getCompany_validTicker() throws Exception {
        when(financialDataService.getCompanyProfile("AAPL")).thenReturn(new CompanyProfile(
                "AAPL",
                "Apple Inc.",
                "Technology",
                "Consumer Electronics",
                "Apple designs consumer electronics.",
                new BigDecimal("3400000000000"),
                "USD",
                "NMS"
        ));

        mockMvc.perform(get("/api/v1/company/AAPL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("AAPL"))
                .andExpect(jsonPath("$.companyName").value("Apple Inc."))
                .andExpect(jsonPath("$.sector").value("Technology"));
    }

    @Test
    void getCompany_invalidTicker() throws Exception {
        mockMvc.perform(get("/api/v1/company/!!!"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getStock_unknownTicker() throws Exception {
        when(financialDataService.getQuote("ZZZZ"))
                .thenThrow(new ResourceNotFoundException("Unknown ticker ZZZZ"));

        mockMvc.perform(get("/api/v1/stock/ZZZZ"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getHistory_validTicker() throws Exception {
        when(financialDataService.getHistory("AAPL", "1y")).thenReturn(new PriceHistory(
                "AAPL",
                "1y",
                List.of(new PriceBar(LocalDate.of(2024, 8, 18), null, null, null, new BigDecimal("227.52"), 51_000_000L))
        ));

        mockMvc.perform(get("/api/v1/history/AAPL").param("period", "1y"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("AAPL"))
                .andExpect(jsonPath("$.prices[0].close").value(227.52));
    }

    @Test
    void getHistory_invalidPeriod() throws Exception {
        when(financialDataService.getHistory("AAPL", "decade"))
                .thenThrow(new BusinessException("Invalid history period. Allowed values: 1d, 5d, 1mo, 3mo, 6mo, 1y, 2y, 5y, 10y, ytd, max"));

        mockMvc.perform(get("/api/v1/history/AAPL").param("period", "decade"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getFinancials_validTicker() throws Exception {
        when(financialDataService.getFinancials("AAPL")).thenReturn(new FinancialStatements(
                "AAPL",
                List.of(new FinancialPeriod(LocalDate.of(2024, 9, 27), Map.of("netIncome", new BigDecimal("93736000000")))),
                List.of(),
                List.of(),
                new KeyMetrics(new BigDecimal("32.1"), null, null, null, null, null, null, null, null, null, null, null)
        ));

        mockMvc.perform(get("/api/v1/financials/AAPL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("AAPL"))
                .andExpect(jsonPath("$.incomeStatement[0].lineItems.netIncome").value(93736000000L))
                .andExpect(jsonPath("$.keyMetrics.trailingPE").value(32.1));
    }

    @Test
    void getStock_providerFailure() throws Exception {
        when(financialDataService.getQuote("AAPL"))
                .thenThrow(new ExternalProviderException("Financial data provider is unreachable"));

        mockMvc.perform(get("/api/v1/stock/AAPL"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.message").value("Financial data provider is unreachable"));
    }
}

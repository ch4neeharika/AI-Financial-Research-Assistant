package com.aifinancial.research.controller;

import com.aifinancial.research.dto.market.CompanyProfile;
import com.aifinancial.research.dto.market.FinancialStatements;
import com.aifinancial.research.dto.market.PriceHistory;
import com.aifinancial.research.dto.market.StockQuote;
import com.aifinancial.research.market.Tickers;
import com.aifinancial.research.service.FinancialDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Market Data")
public class FinancialDataController {

    private final FinancialDataService financialDataService;

    @GetMapping("/company/{ticker}")
    @Operation(summary = "Get a public company profile")
    public CompanyProfile getCompany(
            @PathVariable @Pattern(regexp = Tickers.PATTERN, message = "Invalid ticker symbol") String ticker
    ) {
        return financialDataService.getCompanyProfile(ticker);
    }

    @GetMapping("/stock/{ticker}")
    @Operation(summary = "Get the latest stock quote")
    public StockQuote getStock(
            @PathVariable @Pattern(regexp = Tickers.PATTERN, message = "Invalid ticker symbol") String ticker
    ) {
        return financialDataService.getQuote(ticker);
    }

    @GetMapping("/financials/{ticker}")
    @Operation(summary = "Get financial statements and key metrics")
    public FinancialStatements getFinancials(
            @PathVariable @Pattern(regexp = Tickers.PATTERN, message = "Invalid ticker symbol") String ticker
    ) {
        return financialDataService.getFinancials(ticker);
    }

    @GetMapping("/history/{ticker}")
    @Operation(summary = "Get historical daily prices")
    public PriceHistory getHistory(
            @PathVariable @Pattern(regexp = Tickers.PATTERN, message = "Invalid ticker symbol") String ticker,
            @RequestParam(defaultValue = "1y") String period
    ) {
        return financialDataService.getHistory(ticker, period);
    }
}

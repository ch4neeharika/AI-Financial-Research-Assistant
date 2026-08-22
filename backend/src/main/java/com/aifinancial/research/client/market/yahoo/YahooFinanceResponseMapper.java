package com.aifinancial.research.client.market.yahoo;

import com.aifinancial.research.dto.market.CompanyProfile;
import com.aifinancial.research.dto.market.FinancialPeriod;
import com.aifinancial.research.dto.market.FinancialStatements;
import com.aifinancial.research.dto.market.KeyMetrics;
import com.aifinancial.research.dto.market.PriceBar;
import com.aifinancial.research.dto.market.PriceHistory;
import com.aifinancial.research.dto.market.StockQuote;
import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class YahooFinanceResponseMapper {

    private static final Set<String> SKIPPED_STATEMENT_FIELDS = Set.of("maxAge", "endDate");

    private YahooFinanceResponseMapper() {
    }

    static boolean isChartMissing(JsonNode root) {
        JsonNode chart = root.path("chart");
        return chart.path("result").isMissingNode()
                || chart.path("result").isNull()
                || !chart.path("result").isArray()
                || chart.path("result").isEmpty()
                || chart.hasNonNull("error") && !chart.path("error").isNull();
    }

    static boolean isQuoteSummaryMissing(JsonNode root) {
        JsonNode summary = root.path("quoteSummary");
        return summary.path("result").isMissingNode()
                || summary.path("result").isNull()
                || !summary.path("result").isArray()
                || summary.path("result").isEmpty()
                || summary.hasNonNull("error") && !summary.path("error").isNull();
    }

    static JsonNode chartResult(JsonNode root) {
        return root.path("chart").path("result").path(0);
    }

    static JsonNode quoteSummaryResult(JsonNode root) {
        return root.path("quoteSummary").path("result").path(0);
    }

    static CompanyProfile toCompanyProfile(String ticker, JsonNode summary) {
        JsonNode profile = summary.path("assetProfile");
        JsonNode price = summary.path("price");
        JsonNode details = summary.path("summaryDetail");

        return new CompanyProfile(
                ticker,
                firstText(price, "longName", "shortName"),
                text(profile, "sector"),
                text(profile, "industry"),
                text(profile, "longBusinessSummary"),
                firstDecimal(price, "marketCap", details, "marketCap"),
                firstText(price, "currency", details, "currency"),
                firstText(price, "exchangeName", "fullExchangeName")
        );
    }

    static StockQuote toQuote(String ticker, JsonNode chartResult) {
        JsonNode meta = chartResult.path("meta");
        return new StockQuote(
                ticker,
                firstDecimal(meta, "regularMarketPrice", meta, "previousClose"),
                firstDecimal(meta, "previousClose", meta, "chartPreviousClose"),
                decimal(meta, "regularMarketDayHigh"),
                decimal(meta, "regularMarketDayLow"),
                decimal(meta, "fiftyTwoWeekHigh"),
                decimal(meta, "fiftyTwoWeekLow")
        );
    }

    static PriceHistory toHistory(String ticker, String period, JsonNode chartResult) {
        JsonNode timestamps = chartResult.path("timestamp");
        JsonNode quote = chartResult.path("indicators").path("quote").path(0);
        List<PriceBar> prices = new ArrayList<>();

        if (timestamps.isArray()) {
            for (int i = 0; i < timestamps.size(); i++) {
                BigDecimal close = decimalAt(quote.path("close"), i);
                if (close == null) {
                    continue;
                }
                prices.add(new PriceBar(
                        Instant.ofEpochSecond(timestamps.get(i).asLong()).atZone(ZoneOffset.UTC).toLocalDate(),
                        decimalAt(quote.path("open"), i),
                        decimalAt(quote.path("high"), i),
                        decimalAt(quote.path("low"), i),
                        close,
                        longAt(quote.path("volume"), i)
                ));
            }
        }

        return new PriceHistory(ticker, period, List.copyOf(prices));
    }

    static FinancialStatements toFinancials(String ticker, JsonNode summary) {
        return new FinancialStatements(
                ticker,
                statementPeriods(summary.path("incomeStatementHistory"), "incomeStatementHistory"),
                statementPeriods(summary.path("balanceSheetHistory"), "balanceSheetStatements"),
                statementPeriods(summary.path("cashflowStatementHistory"), "cashflowStatements"),
                toKeyMetrics(summary.path("defaultKeyStatistics"), summary.path("financialData"), summary.path("summaryDetail"))
        );
    }

    private static KeyMetrics toKeyMetrics(JsonNode stats, JsonNode financial, JsonNode details) {
        return new KeyMetrics(
                decimal(stats, "trailingPE"),
                decimal(stats, "forwardPE"),
                firstDecimal(stats, "trailingEps", financial, "totalCashPerShare"),
                decimal(financial, "profitMargins"),
                decimal(financial, "operatingMargins"),
                decimal(financial, "returnOnEquity"),
                decimal(financial, "returnOnAssets"),
                decimal(financial, "revenueGrowth"),
                decimal(financial, "debtToEquity"),
                decimal(financial, "freeCashflow"),
                firstDecimal(details, "dividendYield", stats, "yield"),
                decimal(stats, "beta")
        );
    }

    private static List<FinancialPeriod> statementPeriods(JsonNode module, String preferredListField) {
        if (module == null || module.isMissingNode() || module.isNull()) {
            return List.of();
        }

        JsonNode preferred = module.path(preferredListField);
        if (preferred.isArray() && !preferred.isEmpty()) {
            return mapPeriods(preferred);
        }

        Iterator<Map.Entry<String, JsonNode>> fields = module.fields();
        while (fields.hasNext()) {
            JsonNode value = fields.next().getValue();
            if (value.isArray() && !value.isEmpty()) {
                return mapPeriods(value);
            }
        }
        return List.of();
    }

    private static List<FinancialPeriod> mapPeriods(JsonNode rows) {
        List<FinancialPeriod> periods = new ArrayList<>();
        for (JsonNode row : rows) {
            Map<String, BigDecimal> lineItems = new LinkedHashMap<>();
            Iterator<Map.Entry<String, JsonNode>> fields = row.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                if (SKIPPED_STATEMENT_FIELDS.contains(field.getKey())) {
                    continue;
                }
                BigDecimal value = decimalNode(field.getValue());
                if (value != null) {
                    lineItems.put(field.getKey(), value);
                }
            }
            if (!lineItems.isEmpty() || periodEnd(row) != null) {
                periods.add(new FinancialPeriod(periodEnd(row), Map.copyOf(lineItems)));
            }
        }
        return List.copyOf(periods);
    }

    private static LocalDate periodEnd(JsonNode row) {
        JsonNode endDate = row.path("endDate");
        if (endDate.hasNonNull("fmt")) {
            try {
                String fmt = endDate.get("fmt").asText();
                return fmt.length() >= 10 ? LocalDate.parse(fmt.substring(0, 10)) : LocalDate.parse(fmt);
            } catch (DateTimeParseException ignored) {
                // fall through to epoch seconds
            }
        }
        if (endDate.has("raw") && endDate.get("raw").canConvertToLong()) {
            return Instant.ofEpochSecond(endDate.get("raw").asLong()).atZone(ZoneOffset.UTC).toLocalDate();
        }
        if (endDate.isTextual()) {
            try {
                return LocalDate.parse(endDate.asText().substring(0, Math.min(10, endDate.asText().length())));
            } catch (DateTimeParseException ignored) {
                return null;
            }
        }
        return null;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull()) {
            return null;
        }
        if (value.isTextual()) {
            return blankToNull(value.asText());
        }
        if (value.hasNonNull("fmt")) {
            return blankToNull(value.get("fmt").asText());
        }
        return blankToNull(value.asText());
    }

    private static String firstText(JsonNode node, String... fields) {
        for (String field : fields) {
            String value = text(node, field);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private static String firstText(JsonNode primary, String primaryField, JsonNode secondary, String secondaryField) {
        String value = text(primary, primaryField);
        return value != null ? value : text(secondary, secondaryField);
    }

    private static BigDecimal decimal(JsonNode node, String field) {
        return decimalNode(node.path(field));
    }

    private static BigDecimal firstDecimal(JsonNode primary, String primaryField, JsonNode secondary, String secondaryField) {
        BigDecimal value = decimal(primary, primaryField);
        return value != null ? value : decimal(secondary, secondaryField);
    }

    private static BigDecimal decimalNode(JsonNode value) {
        if (value == null || value.isMissingNode() || value.isNull()) {
            return null;
        }
        if (value.isNumber()) {
            return value.decimalValue();
        }
        if (value.has("raw") && value.get("raw").isNumber()) {
            return value.get("raw").decimalValue();
        }
        if (value.isTextual()) {
            try {
                return new BigDecimal(value.asText());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private static BigDecimal decimalAt(JsonNode array, int index) {
        if (!array.isArray() || index >= array.size()) {
            return null;
        }
        return decimalNode(array.get(index));
    }

    private static Long longAt(JsonNode array, int index) {
        if (!array.isArray() || index >= array.size() || array.get(index).isNull()) {
            return null;
        }
        JsonNode value = array.get(index);
        if (value.isNumber()) {
            return value.longValue();
        }
        if (value.has("raw") && value.get("raw").isNumber()) {
            return value.get("raw").longValue();
        }
        return null;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}

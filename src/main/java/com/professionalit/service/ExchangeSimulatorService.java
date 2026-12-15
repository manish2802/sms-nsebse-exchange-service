
package com.professionalit.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

@Service
public class ExchangeSimulatorService {

    private static class StockState {

        private final BigDecimal open;
        private final BigDecimal previousClose;

        private BigDecimal price;
        private BigDecimal high;
        private BigDecimal low;
        private long volume;

        StockState(BigDecimal previousClose) {
            this.previousClose = previousClose;
            this.open = previousClose;
            this.price = previousClose;
            this.high = previousClose;
            this.low = previousClose;
            this.volume = 0;
        }

        synchronized String generateQuote(String symbol, String exchange) {

            double movement = ThreadLocalRandom.current()
                    .nextDouble(-2.0, 2.0);

            price = price.add(BigDecimal.valueOf(movement))
                    .max(new BigDecimal("0.05"))
                    .setScale(2, RoundingMode.HALF_UP);

            high = high.max(price);
            low = low.min(price);

            volume += ThreadLocalRandom.current()
                    .nextLong(100, 5000);

            return """
                {"symbol":"%s","exchange":"%s","price":%s,"open":%s,"high":%s,"low":%s,"previousClose":%s,"volume":%d,"timestamp":"%s"}
                """.formatted(
                    symbol,
                    exchange,
                    price,
                    open,
                    high,
                    low,
                    previousClose,
                    volume,
                    Instant.now()
            ).trim();
        }
    }

    private final Map<String, Map<String, StockState>> exchangeStocks =
            new LinkedHashMap<>();

    public ExchangeSimulatorService() {

        Map<String, BigDecimal> initialPrices = new LinkedHashMap<>();

        initialPrices.put("RELIANCE", new BigDecimal("1285.50"));
        initialPrices.put("TCS", new BigDecimal("3420.00"));
        initialPrices.put("INFY", new BigDecimal("1510.20"));
        initialPrices.put("HDFCBANK", new BigDecimal("985.40"));
        initialPrices.put("ICICIBANK", new BigDecimal("1325.70"));
        initialPrices.put("SBIN", new BigDecimal("785.60"));
        initialPrices.put("BHARTIARTL", new BigDecimal("1865.40"));
        initialPrices.put("ITC", new BigDecimal("435.20"));
        initialPrices.put("LT", new BigDecimal("3650.00"));
        initialPrices.put("AXISBANK", new BigDecimal("1125.80"));

        initialPrices.put("KOTAKBANK", new BigDecimal("1825.50"));
        initialPrices.put("HINDUNILVR", new BigDecimal("2450.00"));
        initialPrices.put("BAJFINANCE", new BigDecimal("925.40"));
        initialPrices.put("MARUTI", new BigDecimal("11850.00"));
        initialPrices.put("TATAMOTORS", new BigDecimal("685.50"));
        initialPrices.put("SUNPHARMA", new BigDecimal("1725.80"));
        initialPrices.put("TITAN", new BigDecimal("3450.00"));
        initialPrices.put("ASIANPAINT", new BigDecimal("2250.40"));
        initialPrices.put("ULTRACEMCO", new BigDecimal("11250.00"));
        initialPrices.put("NTPC", new BigDecimal("345.60"));

        initialPrices.put("POWERGRID", new BigDecimal("295.40"));
        initialPrices.put("ONGC", new BigDecimal("245.80"));
        initialPrices.put("TATASTEEL", new BigDecimal("155.20"));
        initialPrices.put("JSWSTEEL", new BigDecimal("985.60"));
        initialPrices.put("WIPRO", new BigDecimal("285.40"));
        initialPrices.put("HCLTECH", new BigDecimal("1685.50"));
        initialPrices.put("TECHM", new BigDecimal("1725.00"));
        initialPrices.put("ADANIENT", new BigDecimal("2450.00"));
        initialPrices.put("ADANIPORTS", new BigDecimal("1250.60"));
        initialPrices.put("COALINDIA", new BigDecimal("425.80"));

        initialPrices.put("BAJAJFINSV", new BigDecimal("1650.00"));
        initialPrices.put("NESTLEIND", new BigDecimal("2250.00"));
        initialPrices.put("GRASIM", new BigDecimal("2450.50"));
        initialPrices.put("DIVISLAB", new BigDecimal("6250.00"));
        initialPrices.put("DRREDDY", new BigDecimal("6850.00"));
        initialPrices.put("CIPLA", new BigDecimal("1525.40"));
        initialPrices.put("APOLLOHOSP", new BigDecimal("7250.00"));
        initialPrices.put("EICHERMOT", new BigDecimal("4850.00"));
        initialPrices.put("HEROMOTOCO", new BigDecimal("5250.00"));
        initialPrices.put("M&M", new BigDecimal("3250.00"));

        initialPrices.put("TRENT", new BigDecimal("6250.00"));
        initialPrices.put("BEL", new BigDecimal("385.50"));
        initialPrices.put("HAL", new BigDecimal("4250.00"));
        initialPrices.put("IRCTC", new BigDecimal("825.40"));
        initialPrices.put("INDUSINDBK", new BigDecimal("985.60"));
        initialPrices.put("SBILIFE", new BigDecimal("1725.00"));
        initialPrices.put("HDFCLIFE", new BigDecimal("725.50"));
        initialPrices.put("PIDILITIND", new BigDecimal("2850.00"));
        initialPrices.put("DABUR", new BigDecimal("525.40"));
        initialPrices.put("GAIL", new BigDecimal("185.60"));

        for (String exchange : new String[]{"NSE", "BSE"}) {

            Map<String, StockState> stocks = new LinkedHashMap<>();

            initialPrices.forEach((symbol, price) -> {

                BigDecimal exchangePrice = exchange.equals("BSE")
                        ? price.add(new BigDecimal("0.05"))
                        : price;

                stocks.put(symbol, new StockState(exchangePrice));
            });

            exchangeStocks.put(exchange, stocks);
        }
    }

    public String generateQuotes() {

        StringBuilder result = new StringBuilder();

        exchangeStocks.forEach((exchange, stocks) -> {

            stocks.forEach((symbol, state) -> {

                result.append(
                        state.generateQuote(symbol, exchange)
                ).append("\n");
            });
        });

        return result.toString();
    }
}

package com.coverseed.designing;

import java.math.BigDecimal;
import java.util.function.Function;

/**
 * 使用 lambda 表达式进行委托
 */
public class CalculateNAV {

    public BigDecimal computeStockWorth(final String ticker, final int shares) {
        return priceFinder.apply(ticker).multiply(BigDecimal.valueOf(shares));
    }

    // ... 其他使用 priceFinder（价格查找器）的方法 ...

    private Function<String, BigDecimal> priceFinder;

    public CalculateNAV(final Function<String, BigDecimal> aPriceFinder) {
        priceFinder = aPriceFinder;
    }

    public static void main(String[] args) {
        System.setProperty("http.proxyHost", "127.0.0.1");
        System.setProperty("http.proxyPort", "10808");
        System.setProperty("https.proxyHost", "127.0.0.1");
        System.setProperty("https.proxyPort", "10808");

        final CalculateNAV calculateNav = new CalculateNAV(FinanceData::getPrice);

        System.out.println(String.format("100 股苹果公司的股票价值:: $%.2f",
                calculateNav.computeStockWorth("AAPL", 100)));
    }

}

package com.stockmonitor.service.impl;

import com.stockmonitor.entity.StockPrice;
import com.stockmonitor.service.StockDataFetcher;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 新浪财经数据采集实现
 *
 * 使用新浪免费股票API: http://hq.sinajs.cn/list=股票代码
 * 无需注册，返回的是GBK编码的JS变量赋值
 *
 * 返回字段顺序：
 * [0]名称 [1]开盘 [2]昨收 [3]现价 [4]最高 [5]最低
 * [6]竞买价 [7]竞卖价 [8]成交量(股) [9]成交额(万)
 * [30]日期 [31]时间
 */
@Service
public class SinaFinanceDataFetcher implements StockDataFetcher {

    private static final Logger log = LoggerFactory.getLogger(SinaFinanceDataFetcher.class);

    private final OkHttpClient okHttpClient;

    private static final String SINA_API_URL = "http://hq.sinajs.cn/list=";
    private static final Pattern DATA_PATTERN = Pattern.compile("\"([^\"]*)\"");

    @Value("${stock.fetcher.type:sina}")
    private String fetcherType;

    public SinaFinanceDataFetcher(OkHttpClient okHttpClient) {
        this.okHttpClient = okHttpClient;
    }

    @Override
    public StockPrice fetchStockPrice(String stockCode) {
        try {
            String url = SINA_API_URL + stockCode;
            Request request = new Request.Builder()
                    .url(url)
                    .header("Referer", "https://finance.sina.com.cn")
                    .header("User-Agent", "Mozilla/5.0")
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.warn("获取 {} 数据失败: HTTP {}", stockCode, response.code());
                    return null;
                }

                // 新浪返回的是GBK编码
                byte[] bytes = response.body().bytes();
                String content = new String(bytes, "GBK");

                return parseStockData(stockCode, content);
            }
        } catch (Exception e) {
            log.error("获取 {} 行情异常: {}", stockCode, e.getMessage());
            return null;
        }
    }

    @Override
    public List<StockPrice> fetchStockPrices(List<String> stockCodes) {
        if (stockCodes == null || stockCodes.isEmpty()) return List.of();

        // 新浪支持一次查询多个：list=sh600519,sz000858
        String codeParam = String.join(",", stockCodes);
        try {
            String url = SINA_API_URL + codeParam;
            Request request = new Request.Builder()
                    .url(url)
                    .header("Referer", "https://finance.sina.com.cn")
                    .header("User-Agent", "Mozilla/5.0")
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.warn("批量获取数据失败: HTTP {}", response.code());
                    return List.of();
                }

                byte[] bytes = response.body().bytes();
                String content = new String(bytes, "GBK");

                // 按行分割，每行一个股票的数据
                List<StockPrice> results = new ArrayList<>();
                String[] lines = content.split("\n");
                int idx = 0;
                for (String line : lines) {
                    if (line.contains("=") && idx < stockCodes.size()) {
                        StockPrice sp = parseStockData(stockCodes.get(idx), line);
                        if (sp != null) results.add(sp);
                        idx++;
                    }
                }
                return results;
            }
        } catch (Exception e) {
            log.error("批量获取行情异常: {}", e.getMessage());

            // 降级：逐个获取
            List<StockPrice> results = new ArrayList<>();
            for (String code : stockCodes) {
                StockPrice sp = fetchStockPrice(code);
                if (sp != null) results.add(sp);
            }
            return results;
        }
    }

    @Override
    public String getSourceName() {
        return "新浪财经";
    }

    /**
     * 解析新浪返回的股票数据
     *
     * 返回格式示例：
     * var hq_str_sh600519="贵州茅台,1850.00,1845.00,1855.50,1860.00,1840.00,..."
     */
    private StockPrice parseStockData(String stockCode, String content) {
        Matcher matcher = DATA_PATTERN.matcher(content);
        if (!matcher.find()) {
            log.warn("无法解析 {} 的数据: {}", stockCode, content.substring(0, Math.min(100, content.length())));
            return null;
        }

        String data = matcher.group(1);
        if (data.isEmpty()) return null;

        String[] fields = data.split(",");
        if (fields.length < 32) {
            log.warn("{} 数据字段不足，实际: {}", stockCode, fields.length);
            return null;
        }

        try {
            BigDecimal openPrice = parsePrice(fields[1]);       // 开盘价
            BigDecimal prevClose = parsePrice(fields[2]);       // 昨收价
            BigDecimal currentPrice = parsePrice(fields[3]);    // 当前价
            BigDecimal highPrice = parsePrice(fields[4]);       // 最高价
            BigDecimal lowPrice = parsePrice(fields[5]);        // 最低价
            Long volume = parseLong(fields[8]);                 // 成交量(股)
            BigDecimal amount = parseAmount(fields[9]);         // 成交额(万→元)

            if (currentPrice == null || currentPrice.compareTo(BigDecimal.ZERO) == 0) {
                return null; // 未开盘或停牌
            }

            // 计算涨跌幅
            BigDecimal changePercent = BigDecimal.ZERO;
            if (prevClose != null && prevClose.compareTo(BigDecimal.ZERO) > 0) {
                changePercent = currentPrice.subtract(prevClose)
                        .divide(prevClose, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
            }

            return StockPrice.builder()
                    .stockCode(stockCode)
                    .currentPrice(currentPrice)
                    .openPrice(openPrice)
                    .highPrice(highPrice)
                    .lowPrice(lowPrice)
                    .prevClose(prevClose)
                    .volume(volume != null ? volume : 0L)
                    .amount(amount != null ? amount : BigDecimal.ZERO)
                    .changePercent(changePercent)
                    .recordTime(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("解析 {} 数据出错: {}", stockCode, e.getMessage());
            return null;
        }
    }

    private BigDecimal parsePrice(String value) {
        if (value == null || value.trim().isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private Long parseLong(String value) {
        if (value == null || value.trim().isEmpty()) return 0L;
        try {
            // 新浪成交量可能是整数
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private BigDecimal parseAmount(String value) {
        if (value == null || value.trim().isEmpty()) return BigDecimal.ZERO;
        try {
            // 新浪成交额单位是"万元"，转为"元"
            return new BigDecimal(value.trim()).multiply(new BigDecimal("10000"));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}

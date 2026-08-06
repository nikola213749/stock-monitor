package com.stockmonitor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockmonitor.entity.DailyKline;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 东方财富历史K线数据采集服务
 *
 * 使用东方财富免费HTTP API获取历史日K线数据
 * 无需注册认证，返回JSON格式
 *
 * API说明：
 * - secid: 1.600519 (沪市) / 0.000858 (深市)
 * - klt: 101 (日K), 102 (周K), 103 (月K)
 * - fqt: 0 (不复权), 1 (前复权), 2 (后复权)
 * - lmt: 返回条数
 *
 * 返回字段(fields2):
 * f51=日期, f52=开盘, f53=收盘, f54=最高, f55=最低,
 * f56=成交量(手), f57=成交额, f58=振幅%, f59=涨跌幅%, f60=涨跌额, f61=换手率%
 */
@Service
public class HistoricalDataFetcher {

    private static final Logger log = LoggerFactory.getLogger(HistoricalDataFetcher.class);

    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    private static final String EASTMONEY_KLINE_URL =
            "http://push2his.eastmoney.com/api/qt/stock/kline/get";

    public HistoricalDataFetcher(OkHttpClient okHttpClient, ObjectMapper objectMapper) {
        this.okHttpClient = okHttpClient;
        this.objectMapper = objectMapper;
    }

    /**
     * 获取单只股票的历史日K线数据
     *
     * @param stockCode 股票代码 (如 sh600519, sz000858)
     * @param days      获取最近多少天的数据
     * @return 日K线数据列表（按日期升序）
     */
    public List<DailyKline> fetchDailyKline(String stockCode, int days) {
        String secid = convertToSecId(stockCode);
        if (secid == null) {
            log.warn("无法转换股票代码: {}", stockCode);
            return List.of();
        }

        try {
            String url = EASTMONEY_KLINE_URL +
                    "?secid=" + secid +
                    "&fields1=f1,f2,f3,f4,f5,f6" +
                    "&fields2=f51,f52,f53,f54,f55,f56,f57,f58,f59,f60,f61" +
                    "&klt=101" +    // 日K
                    "&fqt=1" +      // 前复权
                    "&end=20500101" +
                    "&lmt=" + days;

            log.debug("请求东方财富K线API: {}", url);

            Request request = new Request.Builder()
                    .url(url)
                    .header("Referer", "https://quote.eastmoney.com")
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.warn("获取 {} 历史K线失败: HTTP {}", stockCode, response.code());
                    return List.of();
                }

                String json = response.body().string();
                log.debug("{} API响应长度: {} 字符", stockCode, json.length());
                return parseKlineResponse(stockCode, json);
            }
        } catch (Exception e) {
            log.error("获取 {} 历史K线异常: {}", stockCode, e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * 批量获取多只股票的历史日K线数据
     */
    public List<DailyKline> fetchDailyKlines(List<String> stockCodes, int days) {
        List<DailyKline> allResults = new ArrayList<>();
        for (String code : stockCodes) {
            try {
                List<DailyKline> klines = fetchDailyKline(code, days);
                allResults.addAll(klines);
                // 适当延迟避免请求过快
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("批量获取 {} 历史K线异常: {}", code, e.getMessage());
            }
        }
        return allResults;
    }

    /**
     * 将系统股票代码转换为东方财富secid
     * sh600519 → 1.600519
     * sz000858 → 0.000858
     */
    private String convertToSecId(String stockCode) {
        if (stockCode == null || stockCode.length() < 2) return null;
        String prefix = stockCode.substring(0, 2).toLowerCase();
        String code = stockCode.substring(2);
        return switch (prefix) {
            case "sh" -> "1." + code;
            case "sz" -> "0." + code;
            default -> null;
        };
    }

    /**
     * 使用Jackson解析东方财富返回的JSON数据
     *
     * 返回格式示例：
     * {
     *   "rc": 0,
     *   "data": {
     *     "code": "600519",
     *     "market": 1,
     *     "name": "贵州茅台",
     *     "klines": [
     *       "2024-01-15,1850.00,1855.50,1860.00,1840.00,123456,227890000.00,1.08,0.30,5.50,1.23",
     *       ...
     *     ]
     *   }
     * }
     */
    private List<DailyKline> parseKlineResponse(String stockCode, String json) {
        List<DailyKline> result = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(json);

            // 检查rc字段（返回码，0表示成功）
            JsonNode rcNode = root.get("rc");
            if (rcNode != null && rcNode.asInt() != 0) {
                log.warn("{} 东方财富API返回错误: rc={}", stockCode, rcNode.asInt());
                return result;
            }

            JsonNode data = root.get("data");
            if (data == null || data.isNull()) {
                log.warn("{} 东方财富API返回data为空", stockCode);
                return result;
            }

            JsonNode klines = data.get("klines");
            if (klines == null || klines.isNull() || !klines.isArray()) {
                log.debug("{} 历史K线数据为空 (无klines字段)", stockCode);
                return result;
            }

            String stockName = data.has("name") ? data.get("name").asText() : "";

            for (JsonNode klineNode : klines) {
                String line = klineNode.asText();
                if (line == null || line.isEmpty()) continue;

                DailyKline dk = parseKlineItem(stockCode, line);
                if (dk != null) {
                    result.add(dk);
                }
            }

            log.debug("{} ({}) 解析到 {} 条历史K线记录", stockCode, stockName, result.size());

        } catch (Exception e) {
            log.error("解析 {} 历史K线JSON出错: {} - 原始响应前200字符: {}",
                    stockCode, e.getMessage(),
                    json.substring(0, Math.min(200, json.length())));
        }

        return result;
    }

    /**
     * 解析单条K线数据
     * 格式: 日期,开盘,收盘,最高,最低,成交量,成交额,振幅,涨跌幅,涨跌额,换手率
     */
    private DailyKline parseKlineItem(String stockCode, String line) {
        if (line == null || line.isEmpty()) return null;

        String[] fields = line.split(",");
        if (fields.length < 7) {
            log.debug("K线记录字段不足 ({}), 内容: {}", fields.length, line);
            return null;
        }

        try {
            LocalDate tradeDate = LocalDate.parse(fields[0], DateTimeFormatter.ISO_LOCAL_DATE);
            BigDecimal open = new BigDecimal(fields[1]);
            BigDecimal close = new BigDecimal(fields[2]);
            BigDecimal high = new BigDecimal(fields[3]);
            BigDecimal low = new BigDecimal(fields[4]);

            // 成交量单位是"手"，转换为"股"
            long volume = 0;
            try {
                volume = Long.parseLong(fields[5]) * 100;
            } catch (NumberFormatException e) {
                log.trace("解析成交量失败: {}", fields[5]);
            }

            // 成交额
            BigDecimal amount = BigDecimal.ZERO;
            try {
                amount = new BigDecimal(fields[6]);
            } catch (NumberFormatException e) {
                log.trace("解析成交额失败: {}", fields[6]);
            }

            // 涨跌幅
            BigDecimal changePercent = BigDecimal.ZERO;
            if (fields.length >= 9) {
                try {
                    changePercent = new BigDecimal(fields[8]);
                } catch (NumberFormatException e) {
                    log.trace("解析涨跌幅失败: {}", fields[8]);
                }
            }

            return DailyKline.builder()
                    .stockCode(stockCode)
                    .tradeDate(tradeDate)
                    .openPrice(open)
                    .closePrice(close)
                    .highPrice(high)
                    .lowPrice(low)
                    .volume(volume > 0 ? volume : 0L)
                    .amount(amount)
                    .changePercent(changePercent)
                    .build();

        } catch (Exception e) {
            log.debug("解析K线记录失败: {} - {}", line, e.getMessage());
            return null;
        }
    }

    public String getSourceName() {
        return "东方财富";
    }
}

package com.stockmonitor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 股票搜索服务 - 通过东方财富搜索API查找A股股票
 *
 * API说明：
 * - input: 搜索关键词（股票代码或名称）
 * - type=14: A股
 * - 返回匹配的股票列表（代码/名称/市场）
 */
@Service
public class StockSearchService {

    private static final Logger log = LoggerFactory.getLogger(StockSearchService.class);

    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    private static final String EASTMONEY_SEARCH_URL =
            "http://searchapi.eastmoney.com/api/suggest/get";

    public StockSearchService(OkHttpClient okHttpClient, ObjectMapper objectMapper) {
        this.okHttpClient = okHttpClient;
        this.objectMapper = objectMapper;
    }

    /**
     * 搜索A股股票
     *
     * @param keyword 关键词（代码或名称）
     * @param limit   返回条数上限
     * @return 股票搜索结果列表
     */
    public List<Map<String, Object>> searchStocks(String keyword, int limit) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }

        try {
            String encodedKeyword = URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8);
            String url = EASTMONEY_SEARCH_URL +
                    "?input=" + encodedKeyword +
                    "&type=14" +
                    "&token=D43BF722C8E33BDC906FB84D85E326E8" +
                    "&count=" + limit;

            log.debug("搜索股票: keyword={}, url={}", keyword, url);

            Request request = new Request.Builder()
                    .url(url)
                    .header("Referer", "https://quote.eastmoney.com")
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.warn("搜索股票失败: HTTP {}", response.code());
                    return List.of();
                }

                String json = response.body().string();
                return parseSearchResult(json);
            }
        } catch (Exception e) {
            log.error("搜索股票异常: keyword={}, error={}", keyword, e.getMessage());
            return List.of();
        }
    }

    /**
     * 搜索股票（默认返回15条）
     */
    public List<Map<String, Object>> searchStocks(String keyword) {
        return searchStocks(keyword, 15);
    }

    /**
     * 解析搜索结果JSON
     *
     * 返回格式：
     * {
     *   "QuotationCodeTable": {
     *     "Data": [
     *       {
     *         "Code": "600519",          // 纯数字代码
     *         "Name": "贵州茅台",
     *         "MktNum": "1",             // 1=沪市, 0=深市
     *         "Classify": "AStock",      // AStock=股票, Index=指数
     *         "SecurityTypeName": "沪A",
     *         "QuoteID": "1.600519"
     *       },
     *       ...
     *     ]
     *   }
     * }
     */
    private List<Map<String, Object>> parseSearchResult(String json) {
        List<Map<String, Object>> results = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode quotationTable = root.get("QuotationCodeTable");
            if (quotationTable == null || quotationTable.isNull()) return results;

            JsonNode dataArray = quotationTable.get("Data");
            if (dataArray == null || !dataArray.isArray()) return results;

            for (JsonNode item : dataArray) {
                // 过滤掉指数、基金等非股票类型
                String classify = item.has("Classify") ? item.get("Classify").asText() : "";
                if (!"AStock".equals(classify)) continue;

                String code = item.has("Code") ? item.get("Code").asText() : "";
                String name = item.has("Name") ? item.get("Name").asText() : "";
                String mktNum = item.has("MktNum") ? item.get("MktNum").asText() : "";

                if (code.isEmpty()) continue;

                // 根据MktNum判断市场: "1"=沪市(SH), "0"=深市(SZ)
                String market;
                String fullCode;
                if ("1".equals(mktNum)) {
                    market = "SH";
                    fullCode = "sh" + code;
                } else if ("0".equals(mktNum)) {
                    market = "SZ";
                    fullCode = "sz" + code;
                } else {
                    market = "";
                    fullCode = code;
                }

                Map<String, Object> stock = new LinkedHashMap<>();
                stock.put("code", fullCode);
                stock.put("name", name);
                stock.put("market", market);
                stock.put("shortCode", code);
                results.add(stock);
            }

            log.debug("搜索到 {} 条A股结果", results.size());

        } catch (Exception e) {
            log.error("解析搜索结果出错: {}", e.getMessage());
        }

        return results;
    }
}

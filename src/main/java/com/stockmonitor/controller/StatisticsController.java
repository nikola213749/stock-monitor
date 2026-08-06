package com.stockmonitor.controller;

import com.stockmonitor.dto.ApiResponse;
import com.stockmonitor.entity.StockPrice;
import com.stockmonitor.service.DailyKlineService;
import com.stockmonitor.service.StockPriceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 统计查询控制器 - 包含K线数据、市场概览等
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StockPriceService stockPriceService;
    private final DailyKlineService dailyKlineService;

    public StatisticsController(StockPriceService stockPriceService,
                                DailyKlineService dailyKlineService) {
        this.stockPriceService = stockPriceService;
        this.dailyKlineService = dailyKlineService;
    }

    @GetMapping("/{stockCode}/latest")
    public ApiResponse<StockPrice> getLatestPrice(@PathVariable String stockCode) {
        return ApiResponse.success(stockPriceService.getLatestPrice(stockCode));
    }

    @GetMapping("/{stockCode}/history")
    public ApiResponse<List<StockPrice>> getHistory(
            @PathVariable String stockCode,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end) {
        return ApiResponse.success(stockPriceService.getHistoryPrices(stockCode, start, end));
    }

    @GetMapping("/{stockCode}/recent")
    public ApiResponse<List<StockPrice>> getRecent(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "20") int count) {
        return ApiResponse.success(stockPriceService.getRecentPrices(stockCode, count));
    }

    @GetMapping("/{stockCode}/indicators")
    public ApiResponse<Map<String, Object>> getStatistics(
            @PathVariable String stockCode,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end) {
        return ApiResponse.success(stockPriceService.getStatistics(stockCode, start, end));
    }

    @GetMapping("/overview")
    public ApiResponse<List<StockPrice>> getOverview() {
        return ApiResponse.success(stockPriceService.getLatestPrices());
    }

    @GetMapping("/{stockCode}/kline")
    public ApiResponse<List<Map<String, Object>>> getKline(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "daily") String period,
            @RequestParam(defaultValue = "60") int limit) {
        return ApiResponse.success(stockPriceService.getKlineData(stockCode, period, limit));
    }

    @GetMapping("/market")
    public ApiResponse<Map<String, Object>> getMarketOverview() {
        return ApiResponse.success(stockPriceService.getMarketOverview());
    }

    // ---- 历史K线数据管理 ----

    /**
     * 刷新单只股票的历史K线数据
     */
    @PostMapping("/{stockCode}/kline/refresh")
    public ApiResponse<Map<String, Object>> refreshKline(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "30") int days) {
        int count = dailyKlineService.refreshStockKline(stockCode, days);
        return ApiResponse.success(Map.of(
                "stockCode", stockCode,
                "saved", count,
                "days", days
        ));
    }

    /**
     * 刷新所有股票的历史K线数据
     */
    @PostMapping("/kline/refresh-all")
    public ApiResponse<Map<String, Object>> refreshAllKlines(
            @RequestParam(defaultValue = "30") int days) {
        List<String> stockCodes = stockPriceService.getLatestPrices().stream()
                .map(StockPrice::getStockCode)
                .distinct()
                .toList();

        if (stockCodes.isEmpty()) {
            return ApiResponse.error("没有监控中的股票");
        }

        int total = dailyKlineService.refreshAllStocksKline(stockCodes);
        return ApiResponse.success(Map.of(
                "stocks", stockCodes.size(),
                "totalSaved", total
        ));
    }

    /**
     * 获取股票N日趋势统计
     */
    @GetMapping("/{stockCode}/trend")
    public ApiResponse<Map<String, Object>> getTrendStats(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "30") int days) {
        Map<String, Object> stats = dailyKlineService.getTrendStats(stockCode, days);
        stats.put("stockCode", stockCode);
        stats.put("days", days);
        return ApiResponse.success(stats);
    }
}

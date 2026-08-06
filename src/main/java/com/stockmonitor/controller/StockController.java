package com.stockmonitor.controller;

import com.stockmonitor.dto.ApiResponse;
import com.stockmonitor.dto.StockDTO;
import com.stockmonitor.entity.Stock;
import com.stockmonitor.service.DailyKlineService;
import com.stockmonitor.service.StockSearchService;
import com.stockmonitor.service.StockService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 股票管理控制器
 */
@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;
    private final StockSearchService stockSearchService;
    private final DailyKlineService dailyKlineService;

    public StockController(StockService stockService,
                           StockSearchService stockSearchService,
                           DailyKlineService dailyKlineService) {
        this.stockService = stockService;
        this.stockSearchService = stockSearchService;
        this.dailyKlineService = dailyKlineService;
    }

    /** 获取所有监控股票概览 */
    @GetMapping
    public ApiResponse<List<StockDTO>> getAllStocks() {
        return ApiResponse.success(stockService.getStockOverview());
    }

    /** 获取监控列表 */
    @GetMapping("/list")
    public ApiResponse<List<Stock>> getMonitoredList() {
        return ApiResponse.success(stockService.getAllMonitoredStocks());
    }

    /** 本地数据库搜索 */
    @GetMapping("/search")
    public ApiResponse<List<Stock>> search(@RequestParam String keyword) {
        return ApiResponse.success(stockService.searchStocks(keyword));
    }

    /** 搜索A股市场股票（东方财富API，可搜到全市场股票） */
    @GetMapping("/market-search")
    public ApiResponse<List<Map<String, Object>>> marketSearch(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "15") int limit) {
        return ApiResponse.success(stockSearchService.searchStocks(keyword, limit));
    }

    /** 获取单只股票详情 */
    @GetMapping("/{code}")
    public ApiResponse<StockDTO> getStockDetail(@PathVariable String code) {
        return ApiResponse.success(stockService.getStockDetail(code));
    }

    /** 添加股票到监控列表 */
    @PostMapping
    public ApiResponse<Stock> addStock(@RequestBody Map<String, String> params) {
        Stock stock = stockService.addStock(
                params.get("code"),
                params.get("name"),
                params.get("market"),
                params.getOrDefault("industry", "")
        );
        return ApiResponse.success("添加成功", stock);
    }

    /** 批量添加股票 */
    @PostMapping("/batch")
    public ApiResponse<Map<String, Object>> batchAdd(@RequestBody List<Map<String, String>> stocks) {
        int added = 0;
        int skipped = 0;
        for (Map<String, String> s : stocks) {
            try {
                stockService.addStock(
                        s.get("code"),
                        s.get("name"),
                        s.get("market"),
                        s.getOrDefault("industry", ""));
                added++;
            } catch (Exception e) {
                skipped++;
            }
        }
        return ApiResponse.success("批量添加完成", Map.of("added", added, "skipped", skipped));
    }

    /** 更新股票信息 */
    @PutMapping("/{id}")
    public ApiResponse<Stock> updateStock(@PathVariable Long id,
                                          @RequestBody Map<String, String> params) {
        Stock updated = stockService.updateStock(
                id,
                params.get("name"),
                params.get("industry"));
        return ApiResponse.success("更新成功", updated);
    }

    /** 删除股票（同时清理其历史K线数据） */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> removeStock(@PathVariable Long id) {
        // 在删除前获取股票代码用于清理K线数据
        stockService.removeStock(id);
        return ApiResponse.success("删除成功", null);
    }

    /** 批量删除所有监控股票 */
    @DeleteMapping("/batch")
    public ApiResponse<Void> removeAllStocks() {
        List<Stock> all = stockService.getAllMonitoredStocks();
        for (Stock s : all) {
            stockService.removeStock(s.getId());
        }
        return ApiResponse.success("已清空全部" + all.size() + "只股票", null);
    }

    /** 刷新单只股票的历史K线 */
    @PostMapping("/{code}/refresh-kline")
    public ApiResponse<Map<String, Object>> refreshKline(
            @PathVariable String code,
            @RequestParam(defaultValue = "30") int days) {
        int count = dailyKlineService.refreshStockKline(code, days);
        return ApiResponse.success(Map.of(
                "stockCode", code,
                "saved", count,
                "days", days
        ));
    }

    /** 批量刷新所有股票历史K线 */
    @PostMapping("/refresh-all-kline")
    public ApiResponse<Map<String, Object>> refreshAllKlines(
            @RequestParam(defaultValue = "30") int days) {
        List<String> stockCodes = stockService.getAllMonitoredStocks().stream()
                .map(Stock::getCode)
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
}

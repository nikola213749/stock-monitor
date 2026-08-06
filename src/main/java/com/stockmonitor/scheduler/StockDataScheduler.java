package com.stockmonitor.scheduler;

import com.stockmonitor.entity.Stock;
import com.stockmonitor.entity.StockPrice;
import com.stockmonitor.repository.StockRepository;
import com.stockmonitor.service.AlertService;
import com.stockmonitor.service.DailyKlineService;
import com.stockmonitor.service.StockDataFetcher;
import com.stockmonitor.service.StockPriceService;
import com.stockmonitor.websocket.StockWebSocketHandler;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 股票数据定时采集调度器
 *
 * 工作流程：
 * 1. 交易时间每N秒触发一次采集
 * 2. 并行获取所有监控股票的最新行情
 * 3. 批量保存到数据库
 * 4. 通过WebSocket推送给在线客户端
 * 5. 检查价格预警并触发通知
 */
@Component
public class StockDataScheduler {

    private static final Logger log = LoggerFactory.getLogger(StockDataScheduler.class);

    private final StockRepository stockRepository;
    private final StockPriceService stockPriceService;
    private final StockDataFetcher stockDataFetcher;
    private final StockWebSocketHandler webSocketHandler;
    private final AlertService alertService;
    private final DailyKlineService dailyKlineService;

    public StockDataScheduler(StockRepository stockRepository,
                               StockPriceService stockPriceService,
                               StockDataFetcher stockDataFetcher,
                               StockWebSocketHandler webSocketHandler,
                               AlertService alertService,
                               DailyKlineService dailyKlineService) {
        this.stockRepository = stockRepository;
        this.stockPriceService = stockPriceService;
        this.stockDataFetcher = stockDataFetcher;
        this.webSocketHandler = webSocketHandler;
        this.alertService = alertService;
        this.dailyKlineService = dailyKlineService;
    }

    @Value("${stock.fetcher.refresh-interval:5}")
    private int refreshInterval;

    /** 是否开启采集（可通过配置关闭） */
    @Value("${stock.fetcher.enabled:true}")
    private boolean fetcherEnabled;

    /**
     * 定时采集任务 - 固定频率执行
     * 仅在A股交易时间运行：工作日 9:25-11:35, 13:00-15:05
     */
    @Scheduled(fixedDelayString = "${stock.fetcher.refresh-interval:5}000")
    public void fetchStockData() {
        if (!fetcherEnabled) return;
        if (!isTradingTime()) {
            // 非交易时间降低日志频率
            return;
        }

        List<Stock> stocks = stockRepository.findByIsMonitoredTrue();
        if (stocks.isEmpty()) {
            log.debug("无监控股票，跳过采集");
            return;
        }

        log.info("📊 开始采集 {} 只股票数据... (WebSocket在线: {})",
                stocks.size(), webSocketHandler.getOnlineCount());

        long startTime = System.currentTimeMillis();

        // 并行获取数据
        List<StockPrice> prices = fetchAllStocksParallel(stocks);

        // 过滤null值
        List<StockPrice> validPrices = prices.stream()
                .filter(p -> p != null)
                .toList();

        if (!validPrices.isEmpty()) {
            // 1. 批量保存到数据库
            List<StockPrice> savedPrices = stockPriceService.savePrices(validPrices);

            // 2. WebSocket实时推送
            webSocketHandler.broadcast(savedPrices);

            // 3. 检查价格预警
            checkAlerts(savedPrices);

            long elapsed = System.currentTimeMillis() - startTime;
            log.info("✅ 采集完成: {} 只股票, 耗时{}ms, 推送{}个客户端",
                    validPrices.size(), elapsed, webSocketHandler.getOnlineCount());
        }
    }

    /**
     * 并行获取所有股票数据
     */
    private List<StockPrice> fetchAllStocksParallel(List<Stock> stocks) {
        List<StockPrice> results = new ArrayList<>();

        // 分批次处理，避免单次请求过大
        int batchSize = 10;
        for (int i = 0; i < stocks.size(); i += batchSize) {
            int end = Math.min(i + batchSize, stocks.size());
            List<String> batchCodes = stocks.subList(i, end).stream()
                    .map(Stock::getCode)
                    .toList();

            try {
                List<StockPrice> batch = stockDataFetcher.fetchStockPrices(batchCodes);
                if (batch != null) {
                    results.addAll(batch);
                }
            } catch (Exception e) {
                log.error("批次采集失败 [{}..{}]: {}", i, end, e.getMessage());
            }
        }

        return results;
    }

    /**
     * 检查并触发预警
     */
    private void checkAlerts(List<StockPrice> prices) {
        for (StockPrice price : prices) {
            try {
                List<Map<String, Object>> triggered = alertService.checkAlerts(price.getStockCode());
                // 推送预警信息
                for (Map<String, Object> alert : triggered) {
                    webSocketHandler.broadcast(Map.of(
                            "type", "ALERT_TRIGGERED",
                            "data", alert
                    ));
                }
            } catch (Exception e) {
                log.error("预警检查失败 {}: {}", price.getStockCode(), e.getMessage());
            }
        }
    }

    /**
     * 定时刷新历史K线数据 - 每天15:35执行（收盘后）
     */
    @Scheduled(cron = "0 35 15 * * MON-FRI")
    public void refreshHistoricalKlineData() {
        log.info("📈 开始收盘后刷新历史日K线数据...");
        List<Stock> stocks = stockRepository.findByIsMonitoredTrue();
        if (stocks.isEmpty()) return;

        List<String> stockCodes = stocks.stream()
                .map(Stock::getCode)
                .toList();

        int total = dailyKlineService.refreshAllStocksKline(stockCodes);
        log.info("✅ 收盘后历史K线刷新完成: {} 只股票, 共保存{}条记录", stockCodes.size(), total);
    }

    /**
     * 清理历史数据 - 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanOldData() {
        log.info("🧹 开始清理过期数据...");
        try {
            // 清理90天前的日K线数据
            dailyKlineService.cleanOldData(90);
            log.info("✅ 历史数据清理完成");
        } catch (Exception e) {
            log.error("历史数据清理失败: {}", e.getMessage());
        }
    }

    /**
     * 应用启动后立即执行一次数据采集 + 历史K线数据拉取
     */
    @PostConstruct
    public void initialDataFetch() {
        // 异步执行，避免阻塞应用启动
        CompletableFuture.runAsync(() -> {
            try {
                // 等待应用完全启动（给JPA初始化留时间）
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            List<Stock> stocks = stockRepository.findByIsMonitoredTrue();
            if (stocks.isEmpty()) {
                log.info("📭 无监控股票，跳过初始数据采集");
                return;
            }

            // 1. 实时数据采集
            log.info("🚀 执行启动时初始数据采集（{} 只股票）...", stocks.size());
            long startTime = System.currentTimeMillis();

            List<StockPrice> prices = fetchAllStocksParallel(stocks);
            List<StockPrice> validPrices = prices.stream()
                    .filter(p -> p != null)
                    .toList();

            if (!validPrices.isEmpty()) {
                stockPriceService.savePrices(validPrices);
                log.info("✅ 初始实时数据采集完成: {} 条记录, 耗时{}ms",
                        validPrices.size(), System.currentTimeMillis() - startTime);
            } else {
                log.warn("⚠️ 初始数据采集未获取到有效数据，可能API不可达");
            }

            // 2. 历史K线数据拉取（30天）
            log.info("📈 开始拉取历史日K线数据（30天）...");
            try {
                List<String> stockCodes = stocks.stream()
                        .map(Stock::getCode)
                        .toList();
                int total = dailyKlineService.refreshAllStocksKline(stockCodes);
                log.info("✅ 初始历史K线数据拉取完成: {} 条记录", total);
            } catch (Exception e) {
                log.warn("⚠️ 历史K线数据拉取失败 (非致命): {}", e.getMessage());
            }
        });
    }

    /**
     * 判断当前是否为A股交易时间
     * 交易日 9:25-11:35, 13:00-15:05
     */
    private boolean isTradingTime() {
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek day = now.getDayOfWeek();

        // 周末不交易
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return false;
        }

        LocalTime time = now.toLocalTime();
        // 上午盘：9:25 - 11:35
        if (time.isAfter(LocalTime.of(9, 25)) && time.isBefore(LocalTime.of(11, 35))) {
            return true;
        }
        // 下午盘：13:00 - 15:05
        if (time.isAfter(LocalTime.of(13, 0)) && time.isBefore(LocalTime.of(15, 5))) {
            return true;
        }

        return false;
    }
}

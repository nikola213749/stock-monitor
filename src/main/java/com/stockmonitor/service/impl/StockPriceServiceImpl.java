package com.stockmonitor.service.impl;

import com.stockmonitor.entity.DailyKline;
import com.stockmonitor.entity.Stock;
import com.stockmonitor.entity.StockPrice;
import com.stockmonitor.repository.DailyKlineRepository;
import com.stockmonitor.repository.StockPriceRepository;
import com.stockmonitor.repository.StockRepository;
import com.stockmonitor.service.DailyKlineService;
import com.stockmonitor.service.StockPriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StockPriceServiceImpl implements StockPriceService {

    private static final Logger log = LoggerFactory.getLogger(StockPriceServiceImpl.class);

    private final StockPriceRepository stockPriceRepository;
    private final StockRepository stockRepository;
    private final DailyKlineService dailyKlineService;
    private final DailyKlineRepository dailyKlineRepository;

    public StockPriceServiceImpl(StockPriceRepository stockPriceRepository,
                                  StockRepository stockRepository,
                                  DailyKlineService dailyKlineService,
                                  DailyKlineRepository dailyKlineRepository) {
        this.stockPriceRepository = stockPriceRepository;
        this.stockRepository = stockRepository;
        this.dailyKlineService = dailyKlineService;
        this.dailyKlineRepository = dailyKlineRepository;
    }

    @Override
    @Transactional
    public StockPrice savePrice(StockPrice price) {
        return stockPriceRepository.save(price);
    }

    @Override
    @Transactional
    public List<StockPrice> savePrices(List<StockPrice> prices) {
        if (prices == null || prices.isEmpty()) return List.of();
        return stockPriceRepository.saveAll(prices);
    }

    @Override
    public StockPrice getLatestPrice(String stockCode) {
        return stockPriceRepository
                .findTopByStockCodeOrderByRecordTimeDesc(stockCode)
                .orElse(null);
    }

    @Override
    public List<StockPrice> getHistoryPrices(String stockCode, LocalDateTime start, LocalDateTime end) {
        return stockPriceRepository
                .findByStockCodeAndRecordTimeBetweenOrderByRecordTimeAsc(stockCode, start, end);
    }

    @Override
    public List<StockPrice> getRecentPrices(String stockCode, int count) {
        return stockPriceRepository.findRecentByStockCode(stockCode, count);
    }

    @Override
    public Map<String, Object> getStatistics(String stockCode, LocalDateTime start, LocalDateTime end) {
        List<Object[]> stats = stockPriceRepository.calculateStatistics(stockCode, start, end);
        Map<String, Object> result = new LinkedHashMap<>();

        if (stats.isEmpty() || stats.get(0)[0] == null) {
            result.put("message", "暂无数据");
            return result;
        }

        Object[] row = stats.get(0);
        result.put("stockCode", stockCode);
        result.put("avgPrice", row[0]);         // 均价
        result.put("maxPrice", row[1]);         // 最高
        result.put("minPrice", row[2]);         // 最低
        result.put("avgVolume", row[3]);        // 均量
        result.put("avgChangePercent", row[4]); // 平均涨跌幅
        result.put("startTime", start);
        result.put("endTime", end);

        // 计算波动率（标准差）
        List<StockPrice> prices = getHistoryPrices(stockCode, start, end);
        if (prices.size() > 1) {
            double volatility = calculateVolatility(prices);
            result.put("volatility", Math.round(volatility * 10000.0) / 100.0);
        }

        return result;
    }

    @Override
    public List<StockPrice> getLatestPrices() {
        return stockPriceRepository.findLatestPrices();
    }

    @Override
    public List<Map<String, Object>> getKlineData(String stockCode, String period, int limit) {
        // 日K：优先使用历史K线表 + 今日实时聚合
        if ("daily".equals(period)) {
            return getDailyKlineData(stockCode, limit);
        }

        // 周K：从历史K线表聚合或从原始数据聚合
        if ("weekly".equals(period)) {
            return getWeeklyKlineData(stockCode, limit);
        }

        return List.of();
    }

    /**
     * 获取日K线数据：合并历史K线表中的数据 + 今日实时数据
     */
    private List<Map<String, Object>> getDailyKlineData(String stockCode, int limit) {
        // 1. 获取今日实时聚合数据
        Map<String, Object> todayCandle = aggregateTodayData(stockCode);

        // 2. 从DailyKlineService获取合并后的K线数据
        List<Map<String, Object>> klineData = dailyKlineService.getKlineForChart(
                stockCode, limit, todayCandle);

        // 3. 如果历史表没有数据，降级使用原始数据聚合
        if (klineData.isEmpty() && todayCandle != null) {
            klineData.add(todayCandle);
        }

        return klineData;
    }

    /**
     * 获取周K线数据：优先从日K线表聚合，否则从原始数据聚合
     */
    private List<Map<String, Object>> getWeeklyKlineData(String stockCode, int limit) {
        LocalDate fromDate = LocalDate.now().minusDays(limit * 10L);
        List<DailyKline> dailyKlines = dailyKlineRepository
                .findByStockCodeSince(stockCode, fromDate);

        if (!dailyKlines.isEmpty()) {
            return aggregateWeeklyFromDaily(dailyKlines, limit);
        }

        // 降级：从原始价格数据聚合
        LocalDateTime start = LocalDateTime.now().minusDays(limit * 10L);
        List<StockPrice> allPrices = stockPriceRepository
                .findByStockCodeAndRecordTimeBetweenOrderByRecordTimeAsc(
                        stockCode, start, LocalDateTime.now());
        return aggregateWeekly(allPrices, limit);
    }

    /**
     * 聚合今日实时数据为日K线格式
     */
    private Map<String, Object> aggregateTodayData(String stockCode) {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(23, 59, 59);

        List<StockPrice> todayPrices = stockPriceRepository
                .findByStockCodeAndRecordTimeBetweenOrderByRecordTimeAsc(
                        stockCode, todayStart, todayEnd);

        if (todayPrices.isEmpty()) {
            // 尝试获取最新价格作为当前价
            StockPrice latest = stockPriceRepository
                    .findTopByStockCodeOrderByRecordTimeDesc(stockCode)
                    .orElse(null);
            if (latest == null) return null;

            Map<String, Object> candle = new LinkedHashMap<>();
            candle.put("time", today.toString());
            candle.put("open", latest.getOpenPrice() != null
                    && latest.getOpenPrice().compareTo(BigDecimal.ZERO) > 0
                    ? latest.getOpenPrice() : latest.getCurrentPrice());
            candle.put("high", latest.getHighPrice() != null
                    && latest.getHighPrice().compareTo(BigDecimal.ZERO) > 0
                    ? latest.getHighPrice() : latest.getCurrentPrice());
            candle.put("low", latest.getLowPrice() != null
                    && latest.getLowPrice().compareTo(BigDecimal.ZERO) > 0
                    ? latest.getLowPrice() : latest.getCurrentPrice());
            candle.put("close", latest.getCurrentPrice());
            candle.put("volume", latest.getVolume() != null ? latest.getVolume() : 0L);
            return candle;
        }

        todayPrices.sort(Comparator.comparing(StockPrice::getRecordTime));

        BigDecimal open = todayPrices.get(0).getOpenPrice() != null
                && todayPrices.get(0).getOpenPrice().compareTo(BigDecimal.ZERO) > 0
                ? todayPrices.get(0).getOpenPrice()
                : todayPrices.get(0).getCurrentPrice();

        BigDecimal close = todayPrices.get(todayPrices.size() - 1).getCurrentPrice();

        BigDecimal high = todayPrices.stream()
                .map(StockPrice::getHighPrice)
                .filter(Objects::nonNull)
                .filter(p -> p.compareTo(BigDecimal.ZERO) > 0)
                .max(BigDecimal::compareTo)
                .orElse(todayPrices.stream()
                        .map(StockPrice::getCurrentPrice)
                        .max(BigDecimal::compareTo)
                        .orElse(close));

        BigDecimal low = todayPrices.stream()
                .map(StockPrice::getLowPrice)
                .filter(Objects::nonNull)
                .filter(p -> p.compareTo(BigDecimal.ZERO) > 0)
                .min(BigDecimal::compareTo)
                .orElse(todayPrices.stream()
                        .map(StockPrice::getCurrentPrice)
                        .min(BigDecimal::compareTo)
                        .orElse(close));

        long volume = todayPrices.stream()
                .mapToLong(StockPrice::getVolume)
                .sum();

        Map<String, Object> candle = new LinkedHashMap<>();
        candle.put("time", today.toString());
        candle.put("open", open);
        candle.put("high", high);
        candle.put("low", low);
        candle.put("close", close);
        candle.put("volume", volume);
        return candle;
    }

    /**
     * 从日K线数据聚合周K线
     */
    private List<Map<String, Object>> aggregateWeeklyFromDaily(List<DailyKline> dailyKlines, int limit) {
        Map<String, List<DailyKline>> grouped = new LinkedHashMap<>();
        for (DailyKline dk : dailyKlines) {
            LocalDate date = dk.getTradeDate();
            LocalDate weekStart = date.with(DayOfWeek.MONDAY);
            String key = weekStart.toString();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(dk);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<DailyKline>> entry : grouped.entrySet()) {
            List<DailyKline> weekKlines = entry.getValue();
            weekKlines.sort(Comparator.comparing(DailyKline::getTradeDate));

            BigDecimal open = weekKlines.get(0).getOpenPrice();
            BigDecimal close = weekKlines.get(weekKlines.size() - 1).getClosePrice();
            BigDecimal high = weekKlines.stream()
                    .map(DailyKline::getHighPrice)
                    .max(BigDecimal::compareTo).orElse(close);
            BigDecimal low = weekKlines.stream()
                    .map(DailyKline::getLowPrice)
                    .min(BigDecimal::compareTo).orElse(close);
            long volume = weekKlines.stream().mapToLong(DailyKline::getVolume).sum();

            Map<String, Object> candle = new LinkedHashMap<>();
            candle.put("time", entry.getKey());
            candle.put("open", open);
            candle.put("high", high);
            candle.put("low", low);
            candle.put("close", close);
            candle.put("volume", volume);
            result.add(candle);
        }

        result.sort(Comparator.comparing(m -> m.get("time").toString()));
        if (result.size() > limit) {
            result = result.subList(result.size() - limit, result.size());
        }
        return result;
    }

    private List<Map<String, Object>> aggregateDaily(List<StockPrice> prices, int limit) {
        Map<LocalDate, List<StockPrice>> grouped = prices.stream()
                .collect(Collectors.groupingBy(p -> p.getRecordTime().toLocalDate()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<LocalDate, List<StockPrice>> entry : grouped.entrySet()) {
            List<StockPrice> dayPrices = entry.getValue();
            dayPrices.sort(Comparator.comparing(StockPrice::getRecordTime));

            BigDecimal open = dayPrices.get(0).getOpenPrice() != null
                    && dayPrices.get(0).getOpenPrice().compareTo(BigDecimal.ZERO) > 0
                    ? dayPrices.get(0).getOpenPrice()
                    : dayPrices.get(0).getCurrentPrice();

            BigDecimal close = dayPrices.get(dayPrices.size() - 1).getCurrentPrice();
            BigDecimal high = dayPrices.stream()
                    .map(StockPrice::getHighPrice)
                    .filter(Objects::nonNull)
                    .max(BigDecimal::compareTo)
                    .orElse(close);
            BigDecimal low = dayPrices.stream()
                    .map(StockPrice::getLowPrice)
                    .filter(Objects::nonNull)
                    .min(BigDecimal::compareTo)
                    .orElse(close);
            long volume = dayPrices.stream().mapToLong(StockPrice::getVolume).sum();

            Map<String, Object> candle = new LinkedHashMap<>();
            candle.put("time", entry.getKey().toString());
            candle.put("open", open);
            candle.put("high", high);
            candle.put("low", low);
            candle.put("close", close);
            candle.put("volume", volume);
            result.add(candle);
        }

        result.sort(Comparator.comparing(m -> m.get("time").toString()));
        if (result.size() > limit) {
            result = result.subList(result.size() - limit, result.size());
        }
        return result;
    }

    private List<Map<String, Object>> aggregateWeekly(List<StockPrice> prices, int limit) {
        Map<String, List<StockPrice>> grouped = new LinkedHashMap<>();
        for (StockPrice p : prices) {
            LocalDate date = p.getRecordTime().toLocalDate();
            LocalDate weekStart = date.with(DayOfWeek.MONDAY);
            String key = weekStart.toString();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(p);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<StockPrice>> entry : grouped.entrySet()) {
            List<StockPrice> weekPrices = entry.getValue();
            weekPrices.sort(Comparator.comparing(StockPrice::getRecordTime));

            BigDecimal open = weekPrices.get(0).getOpenPrice() != null
                    && weekPrices.get(0).getOpenPrice().compareTo(BigDecimal.ZERO) > 0
                    ? weekPrices.get(0).getOpenPrice()
                    : weekPrices.get(0).getCurrentPrice();

            BigDecimal close = weekPrices.get(weekPrices.size() - 1).getCurrentPrice();
            BigDecimal high = weekPrices.stream()
                    .map(StockPrice::getHighPrice)
                    .filter(Objects::nonNull)
                    .max(BigDecimal::compareTo).orElse(close);
            BigDecimal low = weekPrices.stream()
                    .map(StockPrice::getLowPrice)
                    .filter(Objects::nonNull)
                    .min(BigDecimal::compareTo).orElse(close);
            long volume = weekPrices.stream().mapToLong(StockPrice::getVolume).sum();

            Map<String, Object> candle = new LinkedHashMap<>();
            candle.put("time", entry.getKey());
            candle.put("open", open);
            candle.put("high", high);
            candle.put("low", low);
            candle.put("close", close);
            candle.put("volume", volume);
            result.add(candle);
        }

        result.sort(Comparator.comparing(m -> m.get("time").toString()));
        if (result.size() > limit) {
            result = result.subList(result.size() - limit, result.size());
        }
        return result;
    }

    @Override
    public Map<String, Object> getMarketOverview() {
        List<Stock> stocks = stockRepository.findByIsMonitoredTrue();
        List<StockPrice> latestPrices = stockPriceRepository.findLatestPrices();

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalStocks", stocks.size());

        int upCount = 0, downCount = 0, flatCount = 0;
        BigDecimal totalVolume = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;

        List<Map<String, Object>> gainers = new ArrayList<>();
        List<Map<String, Object>> losers = new ArrayList<>();

        for (StockPrice price : latestPrices) {
            BigDecimal change = price.getChangePercent();
            if (change.compareTo(BigDecimal.ZERO) > 0) upCount++;
            else if (change.compareTo(BigDecimal.ZERO) < 0) downCount++;
            else flatCount++;

            if (price.getVolume() != null) {
                totalVolume = totalVolume.add(BigDecimal.valueOf(price.getVolume()));
            }
            if (price.getAmount() != null) {
                totalAmount = totalAmount.add(price.getAmount());
            }

            String name = stocks.stream()
                    .filter(s -> s.getCode().equals(price.getStockCode()))
                    .findFirst().map(Stock::getName).orElse(price.getStockCode());

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("code", price.getStockCode());
            item.put("name", name);
            item.put("price", price.getCurrentPrice());
            item.put("change", price.getChangePercent());
            item.put("volume", price.getVolume());

            if (change.compareTo(BigDecimal.ZERO) > 0) gainers.add(item);
            else if (change.compareTo(BigDecimal.ZERO) < 0) losers.add(item);
        }

        gainers.sort((a, b) -> ((BigDecimal) b.get("change")).compareTo((BigDecimal) a.get("change")));
        losers.sort((a, b) -> ((BigDecimal) a.get("change")).compareTo((BigDecimal) b.get("change")));

        overview.put("upCount", upCount);
        overview.put("downCount", downCount);
        overview.put("flatCount", flatCount);
        overview.put("totalVolume", totalVolume);
        overview.put("totalAmount", totalAmount);
        overview.put("topGainers", gainers.size() > 5 ? gainers.subList(0, 5) : gainers);
        overview.put("topLosers", losers.size() > 5 ? losers.subList(0, 5) : losers);

        Map<String, List<Stock>> byIndustry = stocks.stream()
                .filter(s -> s.getIndustry() != null)
                .collect(Collectors.groupingBy(Stock::getIndustry));
        List<Map<String, Object>> industryStats = new ArrayList<>();
        for (Map.Entry<String, List<Stock>> e : byIndustry.entrySet()) {
            BigDecimal indAvgChange = BigDecimal.ZERO;
            int count = 0;
            for (Stock s : e.getValue()) {
                StockPrice sp = latestPrices.stream()
                        .filter(p -> p.getStockCode().equals(s.getCode()))
                        .findFirst().orElse(null);
                if (sp != null) {
                    indAvgChange = indAvgChange.add(sp.getChangePercent());
                    count++;
                }
            }
            if (count > 0) {
                indAvgChange = indAvgChange.divide(BigDecimal.valueOf(count), 3, RoundingMode.HALF_UP);
                Map<String, Object> ind = new LinkedHashMap<>();
                ind.put("industry", e.getKey());
                ind.put("stockCount", e.getValue().size());
                ind.put("avgChange", indAvgChange);
                industryStats.add(ind);
            }
        }
        overview.put("industryStats", industryStats);

        // 添加30日趋势统计
        int stocksWith30dUp = 0, stocksWith30dDown = 0;
        for (StockPrice price : latestPrices) {
            Map<String, Object> trend = dailyKlineService.getTrendStats(
                    price.getStockCode(), 30);
            if (trend.containsKey("periodChange")) {
                double periodChange = (double) trend.get("periodChange");
                if (periodChange > 0) stocksWith30dUp++;
                else if (periodChange < 0) stocksWith30dDown++;
            }
        }
        overview.put("stocksWith30dUp", stocksWith30dUp);
        overview.put("stocksWith30dDown", stocksWith30dDown);

        return overview;
    }

    /**
     * 计算价格波动率（标准差）
     */
    private double calculateVolatility(List<StockPrice> prices) {
        double avg = prices.stream()
                .mapToDouble(p -> p.getCurrentPrice().doubleValue())
                .average()
                .orElse(0);

        double variance = prices.stream()
                .mapToDouble(p -> Math.pow(p.getCurrentPrice().doubleValue() - avg, 2))
                .average()
                .orElse(0);

        return Math.sqrt(variance);
    }
}

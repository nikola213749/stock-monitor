package com.stockmonitor.service;

import com.stockmonitor.entity.DailyKline;
import com.stockmonitor.repository.DailyKlineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * 日K线数据服务
 * 负责历史K线数据的获取、存储和查询
 */
@Service
public class DailyKlineService {

    private static final Logger log = LoggerFactory.getLogger(DailyKlineService.class);

    private final DailyKlineRepository dailyKlineRepository;
    private final HistoricalDataFetcher historicalDataFetcher;

    public DailyKlineService(DailyKlineRepository dailyKlineRepository,
                             HistoricalDataFetcher historicalDataFetcher) {
        this.dailyKlineRepository = dailyKlineRepository;
        this.historicalDataFetcher = historicalDataFetcher;
    }

    /**
     * 刷新单只股票的历史K线数据（最近30个交易日）
     */
    @Transactional
    public int refreshStockKline(String stockCode) {
        return refreshStockKline(stockCode, 30);
    }

    /**
     * 刷新单只股票的历史K线数据
     */
    @Transactional
    public int refreshStockKline(String stockCode, int days) {
        log.info("🔄 刷新 {} 历史K线数据 (最近{}天)...", stockCode, days);

        List<DailyKline> fetched = historicalDataFetcher.fetchDailyKline(stockCode, days);
        if (fetched.isEmpty()) {
            log.warn("⚠️ 未获取到 {} 的历史K线数据", stockCode);
            return 0;
        }

        int saved = 0;
        for (DailyKline dk : fetched) {
            // 检查是否已存在（同一股票+同一交易日）
            Optional<DailyKline> existing =
                    dailyKlineRepository.findByStockCodeAndTradeDate(
                            dk.getStockCode(), dk.getTradeDate());

            if (existing.isPresent()) {
                // 更新已有记录
                DailyKline e = existing.get();
                e.setOpenPrice(dk.getOpenPrice());
                e.setHighPrice(dk.getHighPrice());
                e.setLowPrice(dk.getLowPrice());
                e.setClosePrice(dk.getClosePrice());
                e.setVolume(dk.getVolume());
                e.setAmount(dk.getAmount());
                e.setChangePercent(dk.getChangePercent());
                dailyKlineRepository.save(e);
            } else {
                dailyKlineRepository.save(dk);
            }
            saved++;
        }

        log.info("✅ {} 历史K线数据刷新完成: 获取{}条, 保存{}条",
                stockCode, fetched.size(), saved);
        return saved;
    }

    /**
     * 批量刷新所有股票的历史K线数据
     */
    @Transactional
    public int refreshAllStocksKline(List<String> stockCodes) {
        int totalSaved = 0;
        for (String code : stockCodes) {
            try {
                totalSaved += refreshStockKline(code);
            } catch (Exception e) {
                log.error("刷新 {} 历史K线失败: {}", code, e.getMessage());
            }
        }
        log.info("📊 批量历史K线刷新完成: {} 只股票, 共{}条记录", stockCodes.size(), totalSaved);
        return totalSaved;
    }

    /**
     * 获取K线数据用于图表展示
     * 合并历史日K线数据 + 今日实时聚合数据
     *
     * @param stockCode   股票代码
     * @param days        查询天数
     * @param todayCandle 今日实时K线（可为null）
     * @return K线数据列表（按时间升序）
     */
    public List<Map<String, Object>> getKlineForChart(String stockCode, int days,
                                                       Map<String, Object> todayCandle) {
        LocalDate fromDate = LocalDate.now().minusDays(days + 5); // 多取几天缓冲

        List<DailyKline> historyKlines = dailyKlineRepository
                .findByStockCodeSince(stockCode, fromDate);

        List<Map<String, Object>> result = new ArrayList<>();

        // 添加历史K线数据
        for (DailyKline dk : historyKlines) {
            Map<String, Object> candle = new LinkedHashMap<>();
            candle.put("time", dk.getTradeDate().toString());
            candle.put("open", dk.getOpenPrice());
            candle.put("high", dk.getHighPrice());
            candle.put("low", dk.getLowPrice());
            candle.put("close", dk.getClosePrice());
            candle.put("volume", dk.getVolume());
            result.add(candle);
        }

        // 合并今日实时数据
        if (todayCandle != null && !todayCandle.isEmpty()) {
            String todayStr = LocalDate.now().toString();
            // 查找是否已有今日数据
            boolean hasToday = result.stream()
                    .anyMatch(m -> todayStr.equals(m.get("time")));

            if (!hasToday) {
                todayCandle.putIfAbsent("time", todayStr);
                result.add(todayCandle);
            } else {
                // 用实时数据更新今日
                for (int i = 0; i < result.size(); i++) {
                    if (todayStr.equals(result.get(i).get("time"))) {
                        result.set(i, todayCandle);
                        break;
                    }
                }
            }
        }

        // 按时间排序
        result.sort(Comparator.comparing(m -> m.get("time").toString()));

        // 截取最近N天
        if (result.size() > days) {
            result = result.subList(result.size() - days, result.size());
        }

        return result;
    }

    /**
     * 获取股票的涨跌趋势统计
     *
     * @param stockCode 股票代码
     * @param days      统计天数
     * @return 包含涨跌天数和平均涨跌幅的Map
     */
    public Map<String, Object> getTrendStats(String stockCode, int days) {
        LocalDate fromDate = LocalDate.now().minusDays(days + 5);
        List<DailyKline> klines = dailyKlineRepository
                .findByStockCodeSince(stockCode, fromDate);

        Map<String, Object> stats = new LinkedHashMap<>();
        if (klines.isEmpty()) {
            stats.put("totalDays", 0);
            stats.put("upDays", 0);
            stats.put("downDays", 0);
            stats.put("flatDays", 0);
            stats.put("avgChange", 0);
            return stats;
        }

        int upDays = 0, downDays = 0, flatDays = 0;
        double totalChange = 0;
        int count = 0;

        for (DailyKline dk : klines) {
            if (dk.getChangePercent() != null) {
                double change = dk.getChangePercent().doubleValue();
                totalChange += change;
                count++;
                if (change > 0) upDays++;
                else if (change < 0) downDays++;
                else flatDays++;
            }
        }

        stats.put("totalDays", klines.size());
        stats.put("upDays", upDays);
        stats.put("downDays", downDays);
        stats.put("flatDays", flatDays);
        stats.put("avgChange", count > 0 ?
                Math.round(totalChange / count * 100.0) / 100.0 : 0);

        // 计算期间涨跌幅（首尾比较）
        if (klines.size() >= 2) {
            double firstClose = klines.get(0).getClosePrice().doubleValue();
            double lastClose = klines.get(klines.size() - 1).getClosePrice().doubleValue();
            if (firstClose > 0) {
                double periodChange = (lastClose - firstClose) / firstClose * 100;
                stats.put("periodChange", Math.round(periodChange * 100.0) / 100.0);
            }
        }

        return stats;
    }

    /**
     * 清理过期K线数据
     */
    @Transactional
    public void cleanOldData(int retentionDays) {
        LocalDate before = LocalDate.now().minusDays(retentionDays);
        dailyKlineRepository.deleteAllOldKlineData(before);
        log.info("🧹 已清理 {} 之前的日K线数据", before);
    }

    /**
     * 检查某股票是否有历史K线数据
     */
    public boolean hasHistoryData(String stockCode) {
        return dailyKlineRepository.findLatestTradeDate(stockCode).isPresent();
    }
}

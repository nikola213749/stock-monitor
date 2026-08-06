package com.stockmonitor.service;

import com.stockmonitor.entity.StockPrice;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface StockPriceService {

    /** 保存价格快照 */
    StockPrice savePrice(StockPrice price);

    /** 批量保存价格快照 */
    List<StockPrice> savePrices(List<StockPrice> prices);

    /** 获取最新价格 */
    StockPrice getLatestPrice(String stockCode);

    /** 获取历史价格 */
    List<StockPrice> getHistoryPrices(String stockCode, LocalDateTime start, LocalDateTime end);

    /** 获取最近N条价格记录 */
    List<StockPrice> getRecentPrices(String stockCode, int count);

    /** 获取统计信息（均价、最高、最低、均量等） */
    Map<String, Object> getStatistics(String stockCode, LocalDateTime start, LocalDateTime end);

    /** 获取所有股票最新价格 */
    List<StockPrice> getLatestPrices();

    /** 获取K线数据（OHLC） */
    List<Map<String, Object>> getKlineData(String stockCode, String period, int limit);

    /** 获取市场概览 */
    Map<String, Object> getMarketOverview();
}

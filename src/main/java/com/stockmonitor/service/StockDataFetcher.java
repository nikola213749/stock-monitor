package com.stockmonitor.service;

import com.stockmonitor.entity.StockPrice;

import java.util.List;

/**
 * 股票数据采集策略接口 - 策略模式
 *
 * 实现类：
 * - SinaFinanceDataFetcher: 新浪财经实时数据（免费）
 * - 可扩展：EastMoneyFetcher（东方财富）、TencentFetcher（腾讯财经）
 */
public interface StockDataFetcher {

    /**
     * 获取单只股票实时行情
     * @param stockCode 股票代码（如 sh600519）
     * @return 价格快照，获取失败返回null
     */
    StockPrice fetchStockPrice(String stockCode);

    /**
     * 批量获取多只股票实时行情
     * @param stockCodes 股票代码列表
     * @return 价格快照列表
     */
    List<StockPrice> fetchStockPrices(List<String> stockCodes);

    /**
     * 数据源名称
     */
    String getSourceName();
}

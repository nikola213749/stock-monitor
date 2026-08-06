package com.stockmonitor.service;

import com.stockmonitor.dto.StockDTO;
import com.stockmonitor.entity.Stock;

import java.util.List;

/**
 * 股票管理服务接口
 */
public interface StockService {

    /** 获取所有监控中的股票 */
    List<Stock> getAllMonitoredStocks();

    /** 根据代码查找 */
    Stock getByCode(String code);

    /** 添加股票到监控列表 */
    Stock addStock(String code, String name, String market, String industry);

    /** 移除股票 */
    void removeStock(Long id);

    /** 更新股票信息 */
    Stock updateStock(Long id, String name, String industry);

    /** 搜索股票 */
    List<Stock> searchStocks(String keyword);

    /** 获取股票详情（含最新价格和统计指标） */
    StockDTO getStockDetail(String code);

    /** 获取所有股票概览（含最新价格） */
    List<StockDTO> getStockOverview();
}

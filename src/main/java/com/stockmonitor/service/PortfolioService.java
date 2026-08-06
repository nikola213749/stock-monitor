package com.stockmonitor.service;

import com.stockmonitor.dto.PortfolioDTO;
import com.stockmonitor.entity.Portfolio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 投资组合管理服务接口
 */
public interface PortfolioService {

    /** 获取持仓汇总（含盈亏计算） */
    List<PortfolioDTO> getSummary();

    /** 买入股票 */
    Portfolio buy(String stockCode, BigDecimal shares, BigDecimal price);

    /** 卖出股票 */
    Portfolio sell(Long id, BigDecimal shares);

    /** 获取总市值 */
    BigDecimal getTotalMarketValue();

    /** 获取总盈亏 */
    BigDecimal getTotalProfit();

    /** 获取汇总统计 */
    Map<String, Object> getSummaryStats();
}

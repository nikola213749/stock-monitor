package com.stockmonitor.repository;

import com.stockmonitor.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 投资组合数据访问层
 */
@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    /** 根据股票代码查找持仓 */
    Optional<Portfolio> findByStockCode(String stockCode);

    /** 计算总投入成本：SUM(股数 * 成本价) */
    @Query("SELECT COALESCE(SUM(p.shares * p.avgCost), 0) FROM Portfolio p")
    BigDecimal calculateTotalInvestment();

    /** 计算总持仓市值：通过子查询关联每只股票的最新价格 */
    @Query(value = "SELECT COALESCE(SUM(p.shares * " +
           "(SELECT sp.current_price FROM stock_price sp " +
           " WHERE sp.stock_code = p.stock_code " +
           " ORDER BY sp.record_time DESC LIMIT 1)), 0) " +
           "FROM portfolio p", nativeQuery = true)
    BigDecimal calculateTotalMarketValue();
}

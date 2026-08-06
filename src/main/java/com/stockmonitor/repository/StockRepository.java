package com.stockmonitor.repository;

import com.stockmonitor.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * 股票基本信息数据访问层
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    /** 根据股票代码查找 */
    Optional<Stock> findByCode(String code);

    /** 查询所有监控中的股票 */
    List<Stock> findByIsMonitoredTrue();

    /** 按市场查询 */
    List<Stock> findByMarket(String market);

    /** 模糊搜索股票名称或代码 */
    @Query("SELECT s FROM Stock s WHERE s.name LIKE %:keyword% OR s.code LIKE %:keyword%")
    List<Stock> searchByKeyword(String keyword);

    /** 统计各市场股票数量 */
    @Query("SELECT s.market, COUNT(s) FROM Stock s GROUP BY s.market")
    List<Object[]> countByMarket();
}

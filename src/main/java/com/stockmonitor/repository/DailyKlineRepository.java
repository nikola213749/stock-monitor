package com.stockmonitor.repository;

import com.stockmonitor.entity.DailyKline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 日K线数据访问层
 */
@Repository
public interface DailyKlineRepository extends JpaRepository<DailyKline, Long> {

    /** 查询某股票指定日期的K线数据 */
    Optional<DailyKline> findByStockCodeAndTradeDate(String stockCode, LocalDate tradeDate);

    /** 查询某股票最近N个交易日的K线数据（按日期降序） */
    @Query("SELECT d FROM DailyKline d WHERE d.stockCode = :code ORDER BY d.tradeDate DESC LIMIT :limit")
    List<DailyKline> findRecentByStockCode(@Param("code") String code, @Param("limit") int limit);

    /** 查询某股票最近N个交易日的K线数据（按日期升序，用于图表） */
    @Query("SELECT d FROM DailyKline d WHERE d.stockCode = :code AND d.tradeDate >= :fromDate ORDER BY d.tradeDate ASC")
    List<DailyKline> findByStockCodeSince(@Param("code") String code, @Param("fromDate") LocalDate fromDate);

    /** 查询某股票在日期范围内的K线数据 */
    List<DailyKline> findByStockCodeAndTradeDateBetweenOrderByTradeDateAsc(
            String stockCode, LocalDate startDate, LocalDate endDate);

    /** 批量查询多只股票最近N天的K线数据 */
    @Query("SELECT d FROM DailyKline d WHERE d.stockCode IN :codes AND d.tradeDate >= :fromDate ORDER BY d.stockCode, d.tradeDate ASC")
    List<DailyKline> findByStockCodesSince(@Param("codes") List<String> codes, @Param("fromDate") LocalDate fromDate);

    /** 获取某股票最新的K线日期 */
    @Query("SELECT MAX(d.tradeDate) FROM DailyKline d WHERE d.stockCode = :code")
    Optional<LocalDate> findLatestTradeDate(@Param("code") String code);

    /** 删除某股票指定日期之前的K线数据 */
    @Modifying
    @Transactional
    @Query("DELETE FROM DailyKline d WHERE d.stockCode = :code AND d.tradeDate < :before")
    void deleteOldKlineData(@Param("code") String code, @Param("before") LocalDate before);

    /** 批量删除过期K线数据（保留最近N天） */
    @Modifying
    @Transactional
    @Query("DELETE FROM DailyKline d WHERE d.tradeDate < :before")
    void deleteAllOldKlineData(@Param("before") LocalDate before);
}

package com.stockmonitor.repository;

import com.stockmonitor.entity.StockPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 股票价格数据访问层
 */
@Repository
public interface StockPriceRepository extends JpaRepository<StockPrice, Long> {

    /** 查询某股票最新的价格记录 */
    Optional<StockPrice> findTopByStockCodeOrderByRecordTimeDesc(String stockCode);

    /** 查询某股票在时间范围内的价格记录 */
    List<StockPrice> findByStockCodeAndRecordTimeBetweenOrderByRecordTimeAsc(
            String stockCode, LocalDateTime start, LocalDateTime end);

    /** 查询某股票最近N条记录 */
    @Query("SELECT sp FROM StockPrice sp WHERE sp.stockCode = :code ORDER BY sp.recordTime DESC LIMIT :limit")
    List<StockPrice> findRecentByStockCode(@Param("code") String code, @Param("limit") int limit);

    /** 计算某股票在时间段内的统计信息 */
    @Query("SELECT AVG(sp.currentPrice), MAX(sp.currentPrice), MIN(sp.currentPrice), " +
           "AVG(sp.volume), AVG(sp.changePercent) " +
           "FROM StockPrice sp WHERE sp.stockCode = :code AND sp.recordTime BETWEEN :start AND :end")
    List<Object[]> calculateStatistics(@Param("code") String code,
                                       @Param("start") LocalDateTime start,
                                       @Param("end") LocalDateTime end);

    /** 获取今日所有股票最新价格 */
    @Query("SELECT sp FROM StockPrice sp WHERE sp.id IN " +
           "(SELECT MAX(sp2.id) FROM StockPrice sp2 GROUP BY sp2.stockCode)")
    List<StockPrice> findLatestPrices();

    /** 清理过期数据（保留最近N天的数据） */
    @Query("DELETE FROM StockPrice sp WHERE sp.recordTime < :before")
    void deleteOldRecords(@Param("before") LocalDateTime before);
}

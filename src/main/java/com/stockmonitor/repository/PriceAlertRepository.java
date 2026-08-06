package com.stockmonitor.repository;

import com.stockmonitor.entity.PriceAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {

    /** 查询某股票的所有预警 */
    List<PriceAlert> findByStockCode(String stockCode);

    /** 查询所有启用的预警 */
    List<PriceAlert> findByIsEnabledTrue();

    /** 查询所有未触发的启用预警 */
    List<PriceAlert> findByIsEnabledTrueAndIsTriggeredFalse();

    /** 按股票代码和预警类型查找 */
    List<PriceAlert> findByStockCodeAndAlertType(String stockCode, PriceAlert.AlertType alertType);
}

package com.stockmonitor.service;

import com.stockmonitor.dto.PriceAlertDTO;
import com.stockmonitor.entity.PriceAlert;

import java.util.List;
import java.util.Map;

public interface AlertService {

    /** 创建预警 */
    PriceAlert createAlert(PriceAlertDTO dto);

    /** 更新预警 */
    PriceAlert updateAlert(Long id, PriceAlertDTO dto);

    /** 删除预警 */
    void deleteAlert(Long id);

    /** 查询某股票的所有预警 */
    List<PriceAlert> getAlertsByStock(String stockCode);

    /** 查询所有启用预警 */
    List<PriceAlert> getEnabledAlerts();

    /** 检查并触发预警 */
    List<Map<String, Object>> checkAlerts(String stockCode);
}

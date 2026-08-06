package com.stockmonitor.service.impl;

import com.stockmonitor.dto.PriceAlertDTO;
import com.stockmonitor.entity.PriceAlert;
import com.stockmonitor.entity.PriceAlert.AlertType;
import com.stockmonitor.entity.StockPrice;
import com.stockmonitor.repository.PriceAlertRepository;
import com.stockmonitor.repository.StockPriceRepository;
import com.stockmonitor.service.AlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AlertServiceImpl implements AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertServiceImpl.class);

    private final PriceAlertRepository alertRepository;
    private final StockPriceRepository stockPriceRepository;

    public AlertServiceImpl(PriceAlertRepository alertRepository, StockPriceRepository stockPriceRepository) {
        this.alertRepository = alertRepository;
        this.stockPriceRepository = stockPriceRepository;
    }

    @Override
    @Transactional
    public PriceAlert createAlert(PriceAlertDTO dto) {
        PriceAlert alert = PriceAlert.builder()
                .stockCode(dto.getStockCode())
                .alertType(dto.getAlertType())
                .thresholdValue(dto.getThresholdValue())
                .isEnabled(dto.getIsEnabled() != null ? dto.getIsEnabled() : true)
                .isTriggered(false)
                .build();
        return alertRepository.save(alert);
    }

    @Override
    @Transactional
    public PriceAlert updateAlert(Long id, PriceAlertDTO dto) {
        PriceAlert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预警不存在: " + id));

        if (dto.getThresholdValue() != null) alert.setThresholdValue(dto.getThresholdValue());
        if (dto.getAlertType() != null) alert.setAlertType(dto.getAlertType());
        if (dto.getIsEnabled() != null) alert.setIsEnabled(dto.getIsEnabled());

        // 修改后重置触发状态
        alert.setIsTriggered(false);
        alert.setTriggeredAt(null);
        alert.setTriggeredPrice(null);

        return alertRepository.save(alert);
    }

    @Override
    @Transactional
    public void deleteAlert(Long id) {
        alertRepository.deleteById(id);
    }

    @Override
    public List<PriceAlert> getAlertsByStock(String stockCode) {
        return alertRepository.findByStockCode(stockCode);
    }

    @Override
    public List<PriceAlert> getEnabledAlerts() {
        return alertRepository.findByIsEnabledTrueAndIsTriggeredFalse();
    }

    @Override
    public List<Map<String, Object>> checkAlerts(String stockCode) {
        List<Map<String, Object>> triggered = new ArrayList<>();

        List<PriceAlert> alerts = alertRepository
                .findByStockCodeAndAlertType(stockCode, null)
                .stream()
                .filter(a -> a.getIsEnabled() && !a.getIsTriggered())
                .toList();

        if (alerts.isEmpty()) return triggered;

        StockPrice latestPrice = stockPriceRepository
                .findTopByStockCodeOrderByRecordTimeDesc(stockCode)
                .orElse(null);
        if (latestPrice == null) return triggered;

        BigDecimal currentPrice = latestPrice.getCurrentPrice();
        BigDecimal changePercent = latestPrice.getChangePercent();

        for (PriceAlert alert : alerts) {
            boolean shouldTrigger = switch (alert.getAlertType()) {
                case PRICE_ABOVE  -> currentPrice.compareTo(alert.getThresholdValue()) > 0;
                case PRICE_BELOW  -> currentPrice.compareTo(alert.getThresholdValue()) < 0;
                case CHANGE_UP    -> changePercent.compareTo(alert.getThresholdValue()) > 0;
                case CHANGE_DOWN  -> changePercent.compareTo(
                        alert.getThresholdValue().negate()) < 0;
            };

            if (shouldTrigger) {
                alert.setIsTriggered(true);
                alert.setTriggeredAt(LocalDateTime.now());
                alert.setTriggeredPrice(currentPrice);
                alertRepository.save(alert);

                Map<String, Object> info = new LinkedHashMap<>();
                info.put("alertId", alert.getId());
                info.put("stockCode", stockCode);
                info.put("alertType", alert.getAlertType());
                info.put("threshold", alert.getThresholdValue());
                info.put("currentPrice", currentPrice);
                info.put("changePercent", changePercent);
                info.put("triggeredAt", LocalDateTime.now());
                triggered.add(info);

                log.warn("🚨 预警触发! {} {} -> 当前价:{} 阈值:{}",
                        stockCode, alert.getAlertType(), currentPrice, alert.getThresholdValue());
            }
        }

        return triggered;
    }
}

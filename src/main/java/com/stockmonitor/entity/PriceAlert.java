package com.stockmonitor.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 价格预警实体
 */
@Entity
@Table(name = "price_alert")
public class PriceAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock_code", nullable = false, length = 10)
    private String stockCode;

    @Column(name = "alert_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private AlertType alertType;

    @Column(name = "threshold_value", precision = 12, scale = 3)
    private BigDecimal thresholdValue;

    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    @Column(name = "is_triggered")
    private Boolean isTriggered = false;

    @Column(name = "triggered_at")
    private LocalDateTime triggeredAt;

    @Column(name = "triggered_price", precision = 10, scale = 3)
    private BigDecimal triggeredPrice;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum AlertType {
        PRICE_ABOVE, PRICE_BELOW, CHANGE_UP, CHANGE_DOWN
    }

    // ---- Constructors ----

    public PriceAlert() {}

    public PriceAlert(Long id, String stockCode, AlertType alertType, BigDecimal thresholdValue,
                      Boolean isEnabled, Boolean isTriggered, LocalDateTime triggeredAt,
                      BigDecimal triggeredPrice, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.stockCode = stockCode;
        this.alertType = alertType;
        this.thresholdValue = thresholdValue;
        this.isEnabled = isEnabled != null ? isEnabled : true;
        this.isTriggered = isTriggered != null ? isTriggered : false;
        this.triggeredAt = triggeredAt;
        this.triggeredPrice = triggeredPrice;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ---- Getters and Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public AlertType getAlertType() { return alertType; }
    public void setAlertType(AlertType alertType) { this.alertType = alertType; }

    public BigDecimal getThresholdValue() { return thresholdValue; }
    public void setThresholdValue(BigDecimal thresholdValue) { this.thresholdValue = thresholdValue; }

    public Boolean getIsEnabled() { return isEnabled; }
    public void setIsEnabled(Boolean isEnabled) { this.isEnabled = isEnabled; }

    public Boolean getIsTriggered() { return isTriggered; }
    public void setIsTriggered(Boolean isTriggered) { this.isTriggered = isTriggered; }

    public LocalDateTime getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(LocalDateTime triggeredAt) { this.triggeredAt = triggeredAt; }

    public BigDecimal getTriggeredPrice() { return triggeredPrice; }
    public void setTriggeredPrice(BigDecimal triggeredPrice) { this.triggeredPrice = triggeredPrice; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ---- Builder Pattern ----

    public static PriceAlertBuilder builder() { return new PriceAlertBuilder(); }

    public static class PriceAlertBuilder {
        private Long id;
        private String stockCode;
        private AlertType alertType;
        private BigDecimal thresholdValue;
        private Boolean isEnabled = true;
        private Boolean isTriggered = false;
        private LocalDateTime triggeredAt;
        private BigDecimal triggeredPrice;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public PriceAlertBuilder id(Long id) { this.id = id; return this; }
        public PriceAlertBuilder stockCode(String stockCode) { this.stockCode = stockCode; return this; }
        public PriceAlertBuilder alertType(AlertType alertType) { this.alertType = alertType; return this; }
        public PriceAlertBuilder thresholdValue(BigDecimal val) { this.thresholdValue = val; return this; }
        public PriceAlertBuilder isEnabled(Boolean val) { this.isEnabled = val; return this; }
        public PriceAlertBuilder isTriggered(Boolean val) { this.isTriggered = val; return this; }
        public PriceAlertBuilder triggeredAt(LocalDateTime val) { this.triggeredAt = val; return this; }
        public PriceAlertBuilder triggeredPrice(BigDecimal val) { this.triggeredPrice = val; return this; }
        public PriceAlertBuilder createdAt(LocalDateTime val) { this.createdAt = val; return this; }
        public PriceAlertBuilder updatedAt(LocalDateTime val) { this.updatedAt = val; return this; }

        public PriceAlert build() {
            return new PriceAlert(id, stockCode, alertType, thresholdValue, isEnabled,
                    isTriggered, triggeredAt, triggeredPrice, createdAt, updatedAt);
        }
    }
}

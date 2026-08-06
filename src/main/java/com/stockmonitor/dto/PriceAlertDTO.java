package com.stockmonitor.dto;

import com.stockmonitor.entity.PriceAlert;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PriceAlertDTO {

    private Long id;

    @NotBlank(message = "股票代码不能为空")
    private String stockCode;

    @NotNull(message = "预警类型不能为空")
    private PriceAlert.AlertType alertType;

    @NotNull(message = "阈值不能为空")
    private BigDecimal thresholdValue;

    private Boolean isEnabled;
    private Boolean isTriggered;
    private LocalDateTime triggeredAt;
    private BigDecimal triggeredPrice;

    public PriceAlertDTO() {
    }

    public PriceAlertDTO(Long id, String stockCode, PriceAlert.AlertType alertType,
                         BigDecimal thresholdValue, Boolean isEnabled, Boolean isTriggered,
                         LocalDateTime triggeredAt, BigDecimal triggeredPrice) {
        this.id = id;
        this.stockCode = stockCode;
        this.alertType = alertType;
        this.thresholdValue = thresholdValue;
        this.isEnabled = isEnabled;
        this.isTriggered = isTriggered;
        this.triggeredAt = triggeredAt;
        this.triggeredPrice = triggeredPrice;
    }

    // ---- Getters and Setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStockCode() {
        return stockCode;
    }

    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }

    public PriceAlert.AlertType getAlertType() {
        return alertType;
    }

    public void setAlertType(PriceAlert.AlertType alertType) {
        this.alertType = alertType;
    }

    public BigDecimal getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(BigDecimal thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public Boolean getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public Boolean getIsTriggered() {
        return isTriggered;
    }

    public void setIsTriggered(Boolean isTriggered) {
        this.isTriggered = isTriggered;
    }

    public LocalDateTime getTriggeredAt() {
        return triggeredAt;
    }

    public void setTriggeredAt(LocalDateTime triggeredAt) {
        this.triggeredAt = triggeredAt;
    }

    public BigDecimal getTriggeredPrice() {
        return triggeredPrice;
    }

    public void setTriggeredPrice(BigDecimal triggeredPrice) {
        this.triggeredPrice = triggeredPrice;
    }

    // ---- Builder ----

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String stockCode;
        private PriceAlert.AlertType alertType;
        private BigDecimal thresholdValue;
        private Boolean isEnabled;
        private Boolean isTriggered;
        private LocalDateTime triggeredAt;
        private BigDecimal triggeredPrice;

        Builder() {
        }

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder stockCode(String stockCode) {
            this.stockCode = stockCode;
            return this;
        }

        public Builder alertType(PriceAlert.AlertType alertType) {
            this.alertType = alertType;
            return this;
        }

        public Builder thresholdValue(BigDecimal thresholdValue) {
            this.thresholdValue = thresholdValue;
            return this;
        }

        public Builder isEnabled(Boolean isEnabled) {
            this.isEnabled = isEnabled;
            return this;
        }

        public Builder isTriggered(Boolean isTriggered) {
            this.isTriggered = isTriggered;
            return this;
        }

        public Builder triggeredAt(LocalDateTime triggeredAt) {
            this.triggeredAt = triggeredAt;
            return this;
        }

        public Builder triggeredPrice(BigDecimal triggeredPrice) {
            this.triggeredPrice = triggeredPrice;
            return this;
        }

        public PriceAlertDTO build() {
            return new PriceAlertDTO(id, stockCode, alertType, thresholdValue,
                    isEnabled, isTriggered, triggeredAt, triggeredPrice);
        }
    }
}

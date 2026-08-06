package com.stockmonitor.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 持仓数据传输对象 - 包含盈亏信息
 */
public class PortfolioDTO {

    private Long id;
    private String stockCode;
    private String stockName;
    private BigDecimal shares;
    private BigDecimal avgCost;
    private BigDecimal currentPrice;
    private BigDecimal marketValue;
    private BigDecimal totalProfit;
    private BigDecimal profitPercent;
    private LocalDateTime updateTime;

    public PortfolioDTO() {
    }

    public PortfolioDTO(Long id, String stockCode, String stockName,
                        BigDecimal shares, BigDecimal avgCost,
                        BigDecimal currentPrice, BigDecimal marketValue,
                        BigDecimal totalProfit, BigDecimal profitPercent,
                        LocalDateTime updateTime) {
        this.id = id;
        this.stockCode = stockCode;
        this.stockName = stockName;
        this.shares = shares;
        this.avgCost = avgCost;
        this.currentPrice = currentPrice;
        this.marketValue = marketValue;
        this.totalProfit = totalProfit;
        this.profitPercent = profitPercent;
        this.updateTime = updateTime;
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

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }

    public BigDecimal getShares() {
        return shares;
    }

    public void setShares(BigDecimal shares) {
        this.shares = shares;
    }

    public BigDecimal getAvgCost() {
        return avgCost;
    }

    public void setAvgCost(BigDecimal avgCost) {
        this.avgCost = avgCost;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public BigDecimal getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(BigDecimal marketValue) {
        this.marketValue = marketValue;
    }

    public BigDecimal getTotalProfit() {
        return totalProfit;
    }

    public void setTotalProfit(BigDecimal totalProfit) {
        this.totalProfit = totalProfit;
    }

    public BigDecimal getProfitPercent() {
        return profitPercent;
    }

    public void setProfitPercent(BigDecimal profitPercent) {
        this.profitPercent = profitPercent;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    // ---- Builder ----

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String stockCode;
        private String stockName;
        private BigDecimal shares;
        private BigDecimal avgCost;
        private BigDecimal currentPrice;
        private BigDecimal marketValue;
        private BigDecimal totalProfit;
        private BigDecimal profitPercent;
        private LocalDateTime updateTime;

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

        public Builder stockName(String stockName) {
            this.stockName = stockName;
            return this;
        }

        public Builder shares(BigDecimal shares) {
            this.shares = shares;
            return this;
        }

        public Builder avgCost(BigDecimal avgCost) {
            this.avgCost = avgCost;
            return this;
        }

        public Builder currentPrice(BigDecimal currentPrice) {
            this.currentPrice = currentPrice;
            return this;
        }

        public Builder marketValue(BigDecimal marketValue) {
            this.marketValue = marketValue;
            return this;
        }

        public Builder totalProfit(BigDecimal totalProfit) {
            this.totalProfit = totalProfit;
            return this;
        }

        public Builder profitPercent(BigDecimal profitPercent) {
            this.profitPercent = profitPercent;
            return this;
        }

        public Builder updateTime(LocalDateTime updateTime) {
            this.updateTime = updateTime;
            return this;
        }

        public PortfolioDTO build() {
            return new PortfolioDTO(id, stockCode, stockName, shares, avgCost,
                    currentPrice, marketValue, totalProfit, profitPercent, updateTime);
        }
    }
}

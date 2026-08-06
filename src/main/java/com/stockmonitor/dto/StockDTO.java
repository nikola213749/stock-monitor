package com.stockmonitor.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 股票数据传输对象
 */
public class StockDTO {

    // ---- 基本信息 ----
    private Long id;
    private String code;
    private String name;
    private String market;
    private String industry;

    // ---- 实时价格（最新快照） ----
    private BigDecimal currentPrice;
    private BigDecimal openPrice;
    private BigDecimal highPrice;
    private BigDecimal lowPrice;
    private BigDecimal prevClose;
    private BigDecimal changePercent;
    private Long volume;
    private BigDecimal amount;

    // ---- 统计指标 ----
    /** 5日均价 */
    private BigDecimal ma5;
    /** 10日均价 */
    private BigDecimal ma10;
    /** 20日均价 */
    private BigDecimal ma20;
    /** 今日最高 */
    private BigDecimal dayHigh;
    /** 今日最低 */
    private BigDecimal dayLow;
    /** 今日振幅(%) */
    private BigDecimal amplitude;
    /** 近30日涨跌幅(%) */
    private BigDecimal periodChange;

    // ---- 时间 ----
    private LocalDateTime updateTime;

    public StockDTO() {
    }

    public StockDTO(Long id, String code, String name, String market, String industry,
                    BigDecimal currentPrice, BigDecimal openPrice, BigDecimal highPrice,
                    BigDecimal lowPrice, BigDecimal prevClose, BigDecimal changePercent,
                    Long volume, BigDecimal amount, BigDecimal ma5, BigDecimal ma10,
                    BigDecimal ma20, BigDecimal dayHigh, BigDecimal dayLow,
                    BigDecimal amplitude, BigDecimal periodChange, LocalDateTime updateTime) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.market = market;
        this.industry = industry;
        this.currentPrice = currentPrice;
        this.openPrice = openPrice;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.prevClose = prevClose;
        this.changePercent = changePercent;
        this.volume = volume;
        this.amount = amount;
        this.ma5 = ma5;
        this.ma10 = ma10;
        this.ma20 = ma20;
        this.dayHigh = dayHigh;
        this.dayLow = dayLow;
        this.amplitude = amplitude;
        this.periodChange = periodChange;
        this.updateTime = updateTime;
    }

    // ---- Getters and Setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMarket() {
        return market;
    }

    public void setMarket(String market) {
        this.market = market;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public BigDecimal getOpenPrice() {
        return openPrice;
    }

    public void setOpenPrice(BigDecimal openPrice) {
        this.openPrice = openPrice;
    }

    public BigDecimal getHighPrice() {
        return highPrice;
    }

    public void setHighPrice(BigDecimal highPrice) {
        this.highPrice = highPrice;
    }

    public BigDecimal getLowPrice() {
        return lowPrice;
    }

    public void setLowPrice(BigDecimal lowPrice) {
        this.lowPrice = lowPrice;
    }

    public BigDecimal getPrevClose() {
        return prevClose;
    }

    public void setPrevClose(BigDecimal prevClose) {
        this.prevClose = prevClose;
    }

    public BigDecimal getChangePercent() {
        return changePercent;
    }

    public void setChangePercent(BigDecimal changePercent) {
        this.changePercent = changePercent;
    }

    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getMa5() {
        return ma5;
    }

    public void setMa5(BigDecimal ma5) {
        this.ma5 = ma5;
    }

    public BigDecimal getMa10() {
        return ma10;
    }

    public void setMa10(BigDecimal ma10) {
        this.ma10 = ma10;
    }

    public BigDecimal getMa20() {
        return ma20;
    }

    public void setMa20(BigDecimal ma20) {
        this.ma20 = ma20;
    }

    public BigDecimal getDayHigh() {
        return dayHigh;
    }

    public void setDayHigh(BigDecimal dayHigh) {
        this.dayHigh = dayHigh;
    }

    public BigDecimal getDayLow() {
        return dayLow;
    }

    public void setDayLow(BigDecimal dayLow) {
        this.dayLow = dayLow;
    }

    public BigDecimal getAmplitude() {
        return amplitude;
    }

    public void setAmplitude(BigDecimal amplitude) {
        this.amplitude = amplitude;
    }

    public BigDecimal getPeriodChange() {
        return periodChange;
    }

    public void setPeriodChange(BigDecimal periodChange) {
        this.periodChange = periodChange;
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
        private String code;
        private String name;
        private String market;
        private String industry;
        private BigDecimal currentPrice;
        private BigDecimal openPrice;
        private BigDecimal highPrice;
        private BigDecimal lowPrice;
        private BigDecimal prevClose;
        private BigDecimal changePercent;
        private Long volume;
        private BigDecimal amount;
        private BigDecimal ma5;
        private BigDecimal ma10;
        private BigDecimal ma20;
        private BigDecimal dayHigh;
        private BigDecimal dayLow;
        private BigDecimal amplitude;
        private BigDecimal periodChange;
        private LocalDateTime updateTime;

        Builder() {
        }

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder code(String code) {
            this.code = code;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder market(String market) {
            this.market = market;
            return this;
        }

        public Builder industry(String industry) {
            this.industry = industry;
            return this;
        }

        public Builder currentPrice(BigDecimal currentPrice) {
            this.currentPrice = currentPrice;
            return this;
        }

        public Builder openPrice(BigDecimal openPrice) {
            this.openPrice = openPrice;
            return this;
        }

        public Builder highPrice(BigDecimal highPrice) {
            this.highPrice = highPrice;
            return this;
        }

        public Builder lowPrice(BigDecimal lowPrice) {
            this.lowPrice = lowPrice;
            return this;
        }

        public Builder prevClose(BigDecimal prevClose) {
            this.prevClose = prevClose;
            return this;
        }

        public Builder changePercent(BigDecimal changePercent) {
            this.changePercent = changePercent;
            return this;
        }

        public Builder volume(Long volume) {
            this.volume = volume;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder ma5(BigDecimal ma5) {
            this.ma5 = ma5;
            return this;
        }

        public Builder ma10(BigDecimal ma10) {
            this.ma10 = ma10;
            return this;
        }

        public Builder ma20(BigDecimal ma20) {
            this.ma20 = ma20;
            return this;
        }

        public Builder dayHigh(BigDecimal dayHigh) {
            this.dayHigh = dayHigh;
            return this;
        }

        public Builder dayLow(BigDecimal dayLow) {
            this.dayLow = dayLow;
            return this;
        }

        public Builder amplitude(BigDecimal amplitude) {
            this.amplitude = amplitude;
            return this;
        }

        public Builder periodChange(BigDecimal periodChange) {
            this.periodChange = periodChange;
            return this;
        }

        public Builder updateTime(LocalDateTime updateTime) {
            this.updateTime = updateTime;
            return this;
        }

        public StockDTO build() {
            return new StockDTO(id, code, name, market, industry,
                    currentPrice, openPrice, highPrice, lowPrice, prevClose,
                    changePercent, volume, amount, ma5, ma10, ma20,
                    dayHigh, dayLow, amplitude, periodChange, updateTime);
        }
    }
}

package com.stockmonitor.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 日K线数据实体 - 存储每日聚合后的OHLCV数据
 * 用于K线图展示和历史数据查询
 */
@Entity
@Table(name = "daily_kline", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"stock_code", "trade_date"})
})
public class DailyKline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock_code", nullable = false, length = 10)
    private String stockCode;

    @Column(name = "trade_date", nullable = false)
    private LocalDate tradeDate;

    @Column(name = "open_price", precision = 10, scale = 3)
    private BigDecimal openPrice;

    @Column(name = "high_price", precision = 10, scale = 3)
    private BigDecimal highPrice;

    @Column(name = "low_price", precision = 10, scale = 3)
    private BigDecimal lowPrice;

    @Column(name = "close_price", precision = 10, scale = 3)
    private BigDecimal closePrice;

    @Column(name = "volume")
    private Long volume;

    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "change_percent", precision = 8, scale = 3)
    private BigDecimal changePercent;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // ---- Constructors ----

    public DailyKline() {}

    public DailyKline(Long id, String stockCode, LocalDate tradeDate,
                      BigDecimal openPrice, BigDecimal highPrice,
                      BigDecimal lowPrice, BigDecimal closePrice,
                      Long volume, BigDecimal amount, BigDecimal changePercent,
                      LocalDateTime createdAt) {
        this.id = id;
        this.stockCode = stockCode;
        this.tradeDate = tradeDate;
        this.openPrice = openPrice;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.closePrice = closePrice;
        this.volume = volume;
        this.amount = amount;
        this.changePercent = changePercent;
        this.createdAt = createdAt;
    }

    // ---- Getters and Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public LocalDate getTradeDate() { return tradeDate; }
    public void setTradeDate(LocalDate tradeDate) { this.tradeDate = tradeDate; }

    public BigDecimal getOpenPrice() { return openPrice; }
    public void setOpenPrice(BigDecimal openPrice) { this.openPrice = openPrice; }

    public BigDecimal getHighPrice() { return highPrice; }
    public void setHighPrice(BigDecimal highPrice) { this.highPrice = highPrice; }

    public BigDecimal getLowPrice() { return lowPrice; }
    public void setLowPrice(BigDecimal lowPrice) { this.lowPrice = lowPrice; }

    public BigDecimal getClosePrice() { return closePrice; }
    public void setClosePrice(BigDecimal closePrice) { this.closePrice = closePrice; }

    public Long getVolume() { return volume; }
    public void setVolume(Long volume) { this.volume = volume; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getChangePercent() { return changePercent; }
    public void setChangePercent(BigDecimal changePercent) { this.changePercent = changePercent; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    // ---- Builder ----

    public static DailyKlineBuilder builder() { return new DailyKlineBuilder(); }

    public static class DailyKlineBuilder {
        private Long id;
        private String stockCode;
        private LocalDate tradeDate;
        private BigDecimal openPrice;
        private BigDecimal highPrice;
        private BigDecimal lowPrice;
        private BigDecimal closePrice;
        private Long volume;
        private BigDecimal amount;
        private BigDecimal changePercent;
        private LocalDateTime createdAt;

        public DailyKlineBuilder id(Long id) { this.id = id; return this; }
        public DailyKlineBuilder stockCode(String stockCode) { this.stockCode = stockCode; return this; }
        public DailyKlineBuilder tradeDate(LocalDate tradeDate) { this.tradeDate = tradeDate; return this; }
        public DailyKlineBuilder openPrice(BigDecimal openPrice) { this.openPrice = openPrice; return this; }
        public DailyKlineBuilder highPrice(BigDecimal highPrice) { this.highPrice = highPrice; return this; }
        public DailyKlineBuilder lowPrice(BigDecimal lowPrice) { this.lowPrice = lowPrice; return this; }
        public DailyKlineBuilder closePrice(BigDecimal closePrice) { this.closePrice = closePrice; return this; }
        public DailyKlineBuilder volume(Long volume) { this.volume = volume; return this; }
        public DailyKlineBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public DailyKlineBuilder changePercent(BigDecimal changePercent) { this.changePercent = changePercent; return this; }
        public DailyKlineBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public DailyKline build() {
            return new DailyKline(id, stockCode, tradeDate, openPrice, highPrice,
                    lowPrice, closePrice, volume, amount, changePercent, createdAt);
        }
    }
}

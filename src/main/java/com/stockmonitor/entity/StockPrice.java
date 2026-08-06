package com.stockmonitor.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 股票价格记录实体 - 保存每次采集的价格快照
 */
@Entity
@Table(name = "stock_price")
public class StockPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock_code", nullable = false, length = 10)
    private String stockCode;

    @Column(name = "current_price", precision = 10, scale = 3)
    private BigDecimal currentPrice;

    @Column(name = "open_price", precision = 10, scale = 3)
    private BigDecimal openPrice;

    @Column(name = "high_price", precision = 10, scale = 3)
    private BigDecimal highPrice;

    @Column(name = "low_price", precision = 10, scale = 3)
    private BigDecimal lowPrice;

    @Column(name = "prev_close", precision = 10, scale = 3)
    private BigDecimal prevClose;

    @Column(name = "volume")
    private Long volume;

    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "change_percent", precision = 8, scale = 3)
    private BigDecimal changePercent;

    @Column(name = "record_time", nullable = false)
    private LocalDateTime recordTime;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // ---- Constructors ----

    public StockPrice() {}

    public StockPrice(Long id, String stockCode, BigDecimal currentPrice,
                      BigDecimal openPrice, BigDecimal highPrice, BigDecimal lowPrice,
                      BigDecimal prevClose, Long volume, BigDecimal amount,
                      BigDecimal changePercent, LocalDateTime recordTime, LocalDateTime createdAt) {
        this.id = id;
        this.stockCode = stockCode;
        this.currentPrice = currentPrice;
        this.openPrice = openPrice;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.prevClose = prevClose;
        this.volume = volume;
        this.amount = amount;
        this.changePercent = changePercent;
        this.recordTime = recordTime;
        this.createdAt = createdAt;
    }

    // ---- Getters and Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }

    public BigDecimal getOpenPrice() { return openPrice; }
    public void setOpenPrice(BigDecimal openPrice) { this.openPrice = openPrice; }

    public BigDecimal getHighPrice() { return highPrice; }
    public void setHighPrice(BigDecimal highPrice) { this.highPrice = highPrice; }

    public BigDecimal getLowPrice() { return lowPrice; }
    public void setLowPrice(BigDecimal lowPrice) { this.lowPrice = lowPrice; }

    public BigDecimal getPrevClose() { return prevClose; }
    public void setPrevClose(BigDecimal prevClose) { this.prevClose = prevClose; }

    public Long getVolume() { return volume; }
    public void setVolume(Long volume) { this.volume = volume; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getChangePercent() { return changePercent; }
    public void setChangePercent(BigDecimal changePercent) { this.changePercent = changePercent; }

    public LocalDateTime getRecordTime() { return recordTime; }
    public void setRecordTime(LocalDateTime recordTime) { this.recordTime = recordTime; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    // ---- Builder Pattern ----

    public static StockPriceBuilder builder() { return new StockPriceBuilder(); }

    public static class StockPriceBuilder {
        private Long id;
        private String stockCode;
        private BigDecimal currentPrice;
        private BigDecimal openPrice;
        private BigDecimal highPrice;
        private BigDecimal lowPrice;
        private BigDecimal prevClose;
        private Long volume;
        private BigDecimal amount;
        private BigDecimal changePercent;
        private LocalDateTime recordTime;
        private LocalDateTime createdAt;

        public StockPriceBuilder id(Long id) { this.id = id; return this; }
        public StockPriceBuilder stockCode(String stockCode) { this.stockCode = stockCode; return this; }
        public StockPriceBuilder currentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; return this; }
        public StockPriceBuilder openPrice(BigDecimal openPrice) { this.openPrice = openPrice; return this; }
        public StockPriceBuilder highPrice(BigDecimal highPrice) { this.highPrice = highPrice; return this; }
        public StockPriceBuilder lowPrice(BigDecimal lowPrice) { this.lowPrice = lowPrice; return this; }
        public StockPriceBuilder prevClose(BigDecimal prevClose) { this.prevClose = prevClose; return this; }
        public StockPriceBuilder volume(Long volume) { this.volume = volume; return this; }
        public StockPriceBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public StockPriceBuilder changePercent(BigDecimal changePercent) { this.changePercent = changePercent; return this; }
        public StockPriceBuilder recordTime(LocalDateTime recordTime) { this.recordTime = recordTime; return this; }
        public StockPriceBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public StockPrice build() {
            return new StockPrice(id, stockCode, currentPrice, openPrice, highPrice,
                    lowPrice, prevClose, volume, amount, changePercent, recordTime, createdAt);
        }
    }
}

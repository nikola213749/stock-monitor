package com.stockmonitor.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 投资组合持仓实体
 */
@Entity
@Table(name = "portfolio")
public class Portfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock_code", nullable = false, unique = true, length = 10)
    private String stockCode;

    @Column(name = "stock_name", nullable = false, length = 50)
    private String stockName;

    @Column(name = "shares", precision = 15, scale = 2)
    private BigDecimal shares;

    @Column(name = "avg_cost", precision = 10, scale = 3)
    private BigDecimal avgCost;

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

    // ---- Constructors ----

    public Portfolio() {}

    public Portfolio(Long id, String stockCode, String stockName,
                     BigDecimal shares, BigDecimal avgCost,
                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.stockCode = stockCode;
        this.stockName = stockName;
        this.shares = shares;
        this.avgCost = avgCost;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ---- Getters and Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }

    public BigDecimal getShares() { return shares; }
    public void setShares(BigDecimal shares) { this.shares = shares; }

    public BigDecimal getAvgCost() { return avgCost; }
    public void setAvgCost(BigDecimal avgCost) { this.avgCost = avgCost; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ---- Builder Pattern ----

    public static PortfolioBuilder builder() { return new PortfolioBuilder(); }

    public static class PortfolioBuilder {
        private Long id;
        private String stockCode;
        private String stockName;
        private BigDecimal shares;
        private BigDecimal avgCost;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public PortfolioBuilder id(Long id) { this.id = id; return this; }
        public PortfolioBuilder stockCode(String stockCode) { this.stockCode = stockCode; return this; }
        public PortfolioBuilder stockName(String stockName) { this.stockName = stockName; return this; }
        public PortfolioBuilder shares(BigDecimal shares) { this.shares = shares; return this; }
        public PortfolioBuilder avgCost(BigDecimal avgCost) { this.avgCost = avgCost; return this; }
        public PortfolioBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public PortfolioBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Portfolio build() {
            return new Portfolio(id, stockCode, stockName, shares, avgCost, createdAt, updatedAt);
        }
    }
}

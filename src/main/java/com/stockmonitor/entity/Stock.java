package com.stockmonitor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 股票基本信息实体
 */
@Entity
@Table(name = "stock")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 10)
    private String code;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "market", nullable = false, length = 10)
    private String market;

    @Column(name = "industry", length = 50)
    private String industry;

    @Column(name = "is_monitored")
    private Boolean isMonitored = true;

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

    public Stock() {}

    public Stock(Long id, String code, String name, String market, String industry,
                 Boolean isMonitored, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.market = market;
        this.industry = industry;
        this.isMonitored = isMonitored != null ? isMonitored : true;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ---- Getters and Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMarket() { return market; }
    public void setMarket(String market) { this.market = market; }

    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }

    public Boolean getIsMonitored() { return isMonitored; }
    public void setIsMonitored(Boolean isMonitored) { this.isMonitored = isMonitored; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ---- Builder Pattern ----

    public static StockBuilder builder() { return new StockBuilder(); }

    public static class StockBuilder {
        private Long id;
        private String code;
        private String name;
        private String market;
        private String industry;
        private Boolean isMonitored = true;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public StockBuilder id(Long id) { this.id = id; return this; }
        public StockBuilder code(String code) { this.code = code; return this; }
        public StockBuilder name(String name) { this.name = name; return this; }
        public StockBuilder market(String market) { this.market = market; return this; }
        public StockBuilder industry(String industry) { this.industry = industry; return this; }
        public StockBuilder isMonitored(Boolean isMonitored) { this.isMonitored = isMonitored; return this; }
        public StockBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public StockBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Stock build() {
            return new Stock(id, code, name, market, industry, isMonitored, createdAt, updatedAt);
        }
    }
}

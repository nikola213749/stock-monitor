-- ============================================
-- 股票监视统计系统 - 数据库初始化脚本
-- 兼容 H2 和 MySQL 两种数据库
-- ============================================

-- 股票基本信息表
CREATE TABLE IF NOT EXISTS stock (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(10)   NOT NULL,
    name        VARCHAR(50)   NOT NULL,
    market      VARCHAR(10)   NOT NULL,
    industry    VARCHAR(50)   DEFAULT NULL,
    is_monitored BOOLEAN      DEFAULT TRUE,
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_code UNIQUE (code)
);

-- 股票价格记录表
CREATE TABLE IF NOT EXISTS stock_price (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_code    VARCHAR(10)    NOT NULL,
    current_price DECIMAL(10,3)  NOT NULL,
    open_price    DECIMAL(10,3)  DEFAULT NULL,
    high_price    DECIMAL(10,3)  DEFAULT NULL,
    low_price     DECIMAL(10,3)  DEFAULT NULL,
    prev_close    DECIMAL(10,3)  DEFAULT NULL,
    volume        BIGINT         DEFAULT 0,
    amount        DECIMAL(18,2)  DEFAULT 0,
    change_percent DECIMAL(8,3)  DEFAULT 0,
    record_time   TIMESTAMP      NOT NULL,
    created_at    TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_sp_stock_code ON stock_price(stock_code);
CREATE INDEX IF NOT EXISTS idx_sp_record_time ON stock_price(record_time);

-- 价格预警配置表
CREATE TABLE IF NOT EXISTS price_alert (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_code      VARCHAR(10)    NOT NULL,
    alert_type      VARCHAR(20)    NOT NULL,
    threshold_value DECIMAL(12,3)  NOT NULL,
    is_enabled      BOOLEAN        DEFAULT TRUE,
    is_triggered    BOOLEAN        DEFAULT FALSE,
    triggered_at    TIMESTAMP      DEFAULT NULL,
    triggered_price DECIMAL(10,3)  DEFAULT NULL,
    created_at      TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_pa_stock_code ON price_alert(stock_code);
CREATE INDEX IF NOT EXISTS idx_pa_enabled ON price_alert(is_enabled);

-- 插入默认监控的股票（H2用MERGE，MySQL用INSERT IGNORE）
MERGE INTO stock (code, name, market, industry) VALUES
('sh600519', '贵州茅台', 'SH', '白酒');
MERGE INTO stock (code, name, market, industry) VALUES
('sz000858', '五粮液',   'SZ', '白酒');
MERGE INTO stock (code, name, market, industry) VALUES
('sh601318', '中国平安', 'SH', '保险');
MERGE INTO stock (code, name, market, industry) VALUES
('sz300750', '宁德时代', 'SZ', '新能源');
MERGE INTO stock (code, name, market, industry) VALUES
('sh600036', '招商银行', 'SH', '银行');
MERGE INTO stock (code, name, market, industry) VALUES
('sz002594', '比亚迪',   'SZ', '汽车');
MERGE INTO stock (code, name, market, industry) VALUES
('sh688981', '中芯国际', 'SH', '半导体');
MERGE INTO stock (code, name, market, industry) VALUES
('sz000333', '美的集团', 'SZ', '家电');

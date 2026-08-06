package com.stockmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 股票监视统计系统 - 主启动类
 *
 * 功能概述：
 * 1. 实时联网获取股票行情（新浪财经API）
 * 2. 定时刷新股票数据并持久化到MySQL
 * 3. WebSocket实时推送价格变动
 * 4. 价格预警（涨跌幅/价格阈值）
 * 5. 历史数据统计（均线、涨跌幅、波动率等）
 */
@SpringBootApplication
@EnableScheduling
public class StockMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockMonitorApplication.class, args);
        System.out.println("""

                ============================================
                  🚀 股票监视统计系统 启动成功！
                  📡 REST API:  http://localhost:8080/api
                  🔌 WebSocket: ws://localhost:8080/ws/stock
                  📊 监控面板:  http://localhost:8080
                ============================================
                """);
    }
}

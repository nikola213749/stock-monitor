package com.stockmonitor;

import com.stockmonitor.entity.Stock;
import com.stockmonitor.entity.StockPrice;
import com.stockmonitor.entity.PriceAlert;
import com.stockmonitor.entity.PriceAlert.AlertType;
import com.stockmonitor.repository.StockPriceRepository;
import com.stockmonitor.repository.StockRepository;
import com.stockmonitor.service.StockPriceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StockMonitorApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StockPriceRepository stockPriceRepository;

    @Autowired
    private StockPriceService stockPriceService;

    // ===== 基础上下文测试 =====

    @Test
    void contextLoads() {
        assertThat(stockRepository).isNotNull();
        assertThat(stockPriceService).isNotNull();
    }

    // ===== 股票管理测试 =====

    @Test
    void testAddAndQueryStock() {
        // 添加股票
        Stock stock = Stock.builder()
                .code("sh000001")
                .name("上证指数")
                .market("SH")
                .industry("指数")
                .isMonitored(true)
                .build();
        stockRepository.save(stock);

        // 查询
        Stock found = stockRepository.findByCode("sh000001").orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo("上证指数");
    }

    @Test
    void testPriceDataSaveAndQuery() {
        // 保存价格
        StockPrice price = StockPrice.builder()
                .stockCode("sh000001")
                .currentPrice(new BigDecimal("3350.50"))
                .openPrice(new BigDecimal("3340.00"))
                .highPrice(new BigDecimal("3360.00"))
                .lowPrice(new BigDecimal("3335.00"))
                .prevClose(new BigDecimal("3345.00"))
                .volume(1000000L)
                .changePercent(new BigDecimal("0.16"))
                .recordTime(LocalDateTime.now())
                .build();
        stockPriceRepository.save(price);

        // 查询最新价格
        StockPrice latest = stockPriceRepository
                .findTopByStockCodeOrderByRecordTimeDesc("sh000001")
                .orElse(null);
        assertThat(latest).isNotNull();
        assertThat(latest.getCurrentPrice()).isEqualByComparingTo("3350.50");
    }

    // ===== REST API 测试 =====

    @Test
    void testGetStockList() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/stocks/list", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsKey("code");
    }

    @Test
    void testGetStockDetail() {
        // 先创建测试数据
        Stock stock = stockRepository.save(Stock.builder()
                .code("sz000002").name("万科A").market("SZ").industry("房地产").build());

        ResponseEntity<Map> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/stocks/sz000002", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void testSearchStocks() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/stocks/search?keyword=茅台", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    // ===== 统计API测试 =====

    @Test
    void testRecentPrices() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/statistics/sh600519/recent?count=5", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void testOverview() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/statistics/overview", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    // ===== 预警功能测试 =====

    @Test
    void testCreateAlert() {
        PriceAlert alert = PriceAlert.builder()
                .stockCode("sh600519")
                .alertType(AlertType.PRICE_ABOVE)
                .thresholdValue(new BigDecimal("2000"))
                .isEnabled(true)
                .build();

        Map<String, Object> body = Map.of(
                "stockCode", "sh600519",
                "alertType", "PRICE_ABOVE",
                "thresholdValue", 2000
        );

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/alerts", body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}

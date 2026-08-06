package com.stockmonitor.config;

import com.stockmonitor.entity.Stock;
import com.stockmonitor.repository.StockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据初始化器 - 启动时插入默认监控股票
 * 替代 schema.sql 中的 MERGE/INSERT 语句，避免数据库兼容性问题
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final StockRepository stockRepository;

    public DataInitializer(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public void run(String... args) {
        if (stockRepository.count() > 0) {
            log.info("数据库已有 {} 只股票，跳过初始化", stockRepository.count());
            return;
        }

        List<Stock> defaultStocks = List.of(
            Stock.builder().code("sh600519").name("贵州茅台").market("SH").industry("白酒").build(),
            Stock.builder().code("sz000858").name("五粮液").market("SZ").industry("白酒").build(),
            Stock.builder().code("sh601318").name("中国平安").market("SH").industry("保险").build(),
            Stock.builder().code("sz300750").name("宁德时代").market("SZ").industry("新能源").build(),
            Stock.builder().code("sh600036").name("招商银行").market("SH").industry("银行").build(),
            Stock.builder().code("sz002594").name("比亚迪").market("SZ").industry("汽车").build(),
            Stock.builder().code("sh688981").name("中芯国际").market("SH").industry("半导体").build(),
            Stock.builder().code("sz000333").name("美的集团").market("SZ").industry("家电").build()
        );

        stockRepository.saveAll(defaultStocks);
        log.info("✅ 已初始化 {} 只默认监控股票", defaultStocks.size());
    }
}

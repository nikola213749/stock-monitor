package com.stockmonitor.service.impl;

import com.stockmonitor.dto.StockDTO;
import com.stockmonitor.entity.DailyKline;
import com.stockmonitor.entity.Stock;
import com.stockmonitor.entity.StockPrice;
import com.stockmonitor.repository.DailyKlineRepository;
import com.stockmonitor.repository.StockPriceRepository;
import com.stockmonitor.repository.StockRepository;
import com.stockmonitor.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class StockServiceImpl implements StockService {

    private static final Logger log = LoggerFactory.getLogger(StockServiceImpl.class);

    private final StockRepository stockRepository;
    private final StockPriceRepository stockPriceRepository;
    private final DailyKlineRepository dailyKlineRepository;

    public StockServiceImpl(StockRepository stockRepository, StockPriceRepository stockPriceRepository,
                            DailyKlineRepository dailyKlineRepository) {
        this.stockRepository = stockRepository;
        this.stockPriceRepository = stockPriceRepository;
        this.dailyKlineRepository = dailyKlineRepository;
    }

    @Override
    public List<Stock> getAllMonitoredStocks() {
        return stockRepository.findByIsMonitoredTrue();
    }

    @Override
    public Stock getByCode(String code) {
        return stockRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("股票不存在: " + code));
    }

    @Override
    @Transactional
    public Stock addStock(String code, String name, String market, String industry) {
        if (stockRepository.findByCode(code).isPresent()) {
            throw new RuntimeException("股票已存在: " + code);
        }
        Stock stock = Stock.builder()
                .code(code)
                .name(name)
                .market(market.toUpperCase())
                .industry(industry)
                .isMonitored(true)
                .build();
        return stockRepository.save(stock);
    }

    @Override
    @Transactional
    public void removeStock(Long id) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("股票不存在: id=" + id));
        // 清理该股票的历史K线数据
        try {
            dailyKlineRepository.deleteOldKlineData(stock.getCode(), LocalDate.now());
        } catch (Exception e) {
            log.warn("清理 {} 的K线数据失败: {}", stock.getCode(), e.getMessage());
        }
        stockRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Stock updateStock(Long id, String name, String industry) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("股票不存在: id=" + id));
        if (name != null && !name.trim().isEmpty()) {
            stock.setName(name.trim());
        }
        if (industry != null && !industry.trim().isEmpty()) {
            stock.setIndustry(industry.trim());
        }
        return stockRepository.save(stock);
    }

    @Override
    public List<Stock> searchStocks(String keyword) {
        return stockRepository.searchByKeyword(keyword);
    }

    @Override
    public StockDTO getStockDetail(String code) {
        Stock stock = getByCode(code);
        Optional<StockPrice> latestPrice = stockPriceRepository
                .findTopByStockCodeOrderByRecordTimeDesc(code);

        StockDTO.Builder builder = StockDTO.builder()
                .id(stock.getId())
                .code(stock.getCode())
                .name(stock.getName())
                .market(stock.getMarket())
                .industry(stock.getIndustry());

        latestPrice.ifPresent(price -> {
            builder.currentPrice(price.getCurrentPrice())
                   .openPrice(price.getOpenPrice())
                   .highPrice(price.getHighPrice())
                   .lowPrice(price.getLowPrice())
                   .prevClose(price.getPrevClose())
                   .changePercent(price.getChangePercent())
                   .volume(price.getVolume())
                   .amount(price.getAmount())
                   .updateTime(price.getRecordTime());
        });

        // 计算均线
        StockDTO dto = builder.build();
        enrichStatistics(dto, code);
        return dto;
    }

    @Override
    public List<StockDTO> getStockOverview() {
        List<Stock> stocks = stockRepository.findByIsMonitoredTrue();
        List<StockDTO> result = new ArrayList<>();

        // 获取30天前日期用于计算期间涨跌幅
        LocalDate fromDate = LocalDate.now().minusDays(35);

        for (Stock stock : stocks) {
            StockDTO dto = StockDTO.builder()
                    .id(stock.getId())
                    .code(stock.getCode())
                    .name(stock.getName())
                    .market(stock.getMarket())
                    .industry(stock.getIndustry())
                    .build();

            // 填充最新价格
            stockPriceRepository.findTopByStockCodeOrderByRecordTimeDesc(stock.getCode())
                    .ifPresent(price -> {
                        dto.setCurrentPrice(price.getCurrentPrice());
                        dto.setChangePercent(price.getChangePercent());
                        dto.setVolume(price.getVolume());
                        dto.setUpdateTime(price.getRecordTime());
                    });

            // 计算30日期间涨跌幅
            List<DailyKline> recentKlines = dailyKlineRepository
                    .findByStockCodeSince(stock.getCode(), fromDate);
            if (recentKlines.size() >= 2) {
                BigDecimal firstClose = recentKlines.get(0).getClosePrice();
                BigDecimal lastClose = recentKlines.get(recentKlines.size() - 1).getClosePrice();
                if (firstClose.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal periodChange = lastClose.subtract(firstClose)
                            .divide(firstClose, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100));
                    dto.setPeriodChange(periodChange);
                }
            }

            result.add(dto);
        }
        return result;
    }

    /**
     * 丰富统计指标：均线、振幅等
     */
    private void enrichStatistics(StockDTO dto, String stockCode) {
        LocalDateTime endTime = LocalDateTime.now();
        // 取最近25个交易日的数据用于计算均线
        LocalDateTime startTime = endTime.minusDays(35);

        List<StockPrice> recentPrices = stockPriceRepository
                .findByStockCodeAndRecordTimeBetweenOrderByRecordTimeAsc(
                        stockCode, startTime, endTime);

        if (recentPrices.isEmpty()) return;

        // 计算均线（简化：按记录条数近似）
        BigDecimal ma5 = calculateMA(recentPrices, 5);
        BigDecimal ma10 = calculateMA(recentPrices, 10);
        BigDecimal ma20 = calculateMA(recentPrices, 20);

        dto.setMa5(ma5);
        dto.setMa10(ma10);
        dto.setMa20(ma20);

        // 今日振幅
        if (dto.getHighPrice() != null && dto.getLowPrice() != null
                && dto.getPrevClose() != null
                && dto.getPrevClose().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal amplitude = dto.getHighPrice().subtract(dto.getLowPrice())
                    .divide(dto.getPrevClose(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            dto.setAmplitude(amplitude);
            dto.setDayHigh(dto.getHighPrice());
            dto.setDayLow(dto.getLowPrice());
        }
    }

    /** 简单移动平均线计算 */
    private BigDecimal calculateMA(List<StockPrice> prices, int period) {
        if (prices.size() < period) return null;

        List<StockPrice> subset = prices.subList(
                Math.max(0, prices.size() - period), prices.size());

        BigDecimal sum = BigDecimal.ZERO;
        for (StockPrice sp : subset) {
            sum = sum.add(sp.getCurrentPrice());
        }
        return sum.divide(BigDecimal.valueOf(period), 3, RoundingMode.HALF_UP);
    }
}

package com.stockmonitor.service.impl;

import com.stockmonitor.dto.PortfolioDTO;
import com.stockmonitor.entity.Portfolio;
import com.stockmonitor.entity.StockPrice;
import com.stockmonitor.repository.PortfolioRepository;
import com.stockmonitor.repository.StockPriceRepository;
import com.stockmonitor.repository.StockRepository;
import com.stockmonitor.service.PortfolioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 投资组合管理服务实现
 */
@Service
public class PortfolioServiceImpl implements PortfolioService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioServiceImpl.class);

    private final PortfolioRepository portfolioRepository;
    private final StockPriceRepository stockPriceRepository;
    private final StockRepository stockRepository;

    public PortfolioServiceImpl(PortfolioRepository portfolioRepository,
                                StockPriceRepository stockPriceRepository,
                                StockRepository stockRepository) {
        this.portfolioRepository = portfolioRepository;
        this.stockPriceRepository = stockPriceRepository;
        this.stockRepository = stockRepository;
    }

    @Override
    public List<PortfolioDTO> getSummary() {
        List<Portfolio> holdings = portfolioRepository.findAll();
        List<PortfolioDTO> result = new ArrayList<>();

        for (Portfolio p : holdings) {
            PortfolioDTO dto = buildPortfolioDTO(p);
            result.add(dto);
        }

        result.sort(Comparator.comparing(PortfolioDTO::getStockCode));
        return result;
    }

    @Override
    @Transactional
    public Portfolio buy(String stockCode, BigDecimal shares, BigDecimal price) {
        if (shares.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("买入股数必须大于0");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("买入价格必须大于0");
        }

        Optional<Portfolio> existing = portfolioRepository.findByStockCode(stockCode);

        if (existing.isPresent()) {
            // 已有持仓：计算新的平均成本
            Portfolio p = existing.get();
            BigDecimal totalCost = p.getShares().multiply(p.getAvgCost())
                    .add(shares.multiply(price));
            BigDecimal newShares = p.getShares().add(shares);
            BigDecimal newAvgCost = totalCost.divide(newShares, 3, RoundingMode.HALF_UP);

            p.setShares(newShares);
            p.setAvgCost(newAvgCost);
            log.info("增持股票: {} {}股 新均价:{}", stockCode, shares, newAvgCost);
            return portfolioRepository.save(p);
        } else {
            // 新建持仓：从股票信息表获取名称
            String stockName = stockRepository.findByCode(stockCode)
                    .map(s -> s.getName())
                    .orElse(stockCode);

            Portfolio p = Portfolio.builder()
                    .stockCode(stockCode)
                    .stockName(stockName)
                    .shares(shares)
                    .avgCost(price)
                    .build();
            log.info("新建持仓: {} {} {}股 成本:{}", stockCode, stockName, shares, price);
            return portfolioRepository.save(p);
        }
    }

    @Override
    @Transactional
    public Portfolio sell(Long id, BigDecimal shares) {
        Portfolio p = portfolioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("持仓不存在: " + id));

        // 负数或0表示全部卖出
        BigDecimal sellShares = shares.compareTo(BigDecimal.ZERO) <= 0 ? p.getShares() : shares;

        if (sellShares.compareTo(p.getShares()) > 0) {
            throw new RuntimeException("卖出股数超过持仓: " + p.getShares());
        }

        BigDecimal remaining = p.getShares().subtract(sellShares);
        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            portfolioRepository.delete(p);
            log.info("清仓股票: {} {}股", p.getStockCode(), sellShares);
            return null;
        } else {
            p.setShares(remaining);
            log.info("减仓股票: {} {}股 剩余:{}", p.getStockCode(), sellShares, remaining);
            return portfolioRepository.save(p);
        }
    }

    @Override
    public BigDecimal getTotalMarketValue() {
        BigDecimal result = portfolioRepository.calculateTotalMarketValue();
        return result != null ? result : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getTotalProfit() {
        List<PortfolioDTO> summary = getSummary();
        return summary.stream()
                .map(dto -> dto.getTotalProfit() != null ? dto.getTotalProfit() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Map<String, Object> getSummaryStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        BigDecimal totalInvestment = portfolioRepository.calculateTotalInvestment();
        BigDecimal totalMarketValue = getTotalMarketValue();
        BigDecimal totalProfit = BigDecimal.ZERO;

        if (totalMarketValue.compareTo(BigDecimal.ZERO) > 0
                && totalInvestment != null
                && totalInvestment.compareTo(BigDecimal.ZERO) > 0) {
            totalProfit = totalMarketValue.subtract(totalInvestment);
        } else {
            // 如果SQL查询不准确，回退到逐条计算
            totalProfit = getTotalProfit();
            if (totalMarketValue.compareTo(BigDecimal.ZERO) == 0) {
                totalMarketValue = getSummary().stream()
                        .map(dto -> dto.getMarketValue() != null ? dto.getMarketValue() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
        }

        BigDecimal profitPercent = BigDecimal.ZERO;
        if (totalInvestment != null && totalInvestment.compareTo(BigDecimal.ZERO) > 0) {
            profitPercent = totalProfit.divide(totalInvestment, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        stats.put("totalInvestment", totalInvestment != null ? totalInvestment : BigDecimal.ZERO);
        stats.put("totalMarketValue", totalMarketValue);
        stats.put("totalProfit", totalProfit);
        stats.put("profitPercent", profitPercent);
        stats.put("holdingCount", portfolioRepository.count());

        return stats;
    }

    /**
     * 根据持仓实体构建包含盈亏信息的DTO
     */
    private PortfolioDTO buildPortfolioDTO(Portfolio p) {
        PortfolioDTO.Builder builder = PortfolioDTO.builder()
                .id(p.getId())
                .stockCode(p.getStockCode())
                .stockName(p.getStockName())
                .shares(p.getShares())
                .avgCost(p.getAvgCost());

        // 获取最新价格并计算盈亏
        Optional<StockPrice> latestPrice = stockPriceRepository
                .findTopByStockCodeOrderByRecordTimeDesc(p.getStockCode());

        latestPrice.ifPresent(price -> {
            BigDecimal currentPrice = price.getCurrentPrice();
            builder.currentPrice(currentPrice);
            builder.updateTime(price.getRecordTime());

            // 市值 = 当前价 * 股数
            BigDecimal marketValue = currentPrice.multiply(p.getShares())
                    .setScale(2, RoundingMode.HALF_UP);
            builder.marketValue(marketValue);

            // 盈亏 = (当前价 - 成本价) * 股数
            if (p.getAvgCost() != null && p.getAvgCost().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal profitPerShare = currentPrice.subtract(p.getAvgCost());
                BigDecimal totalProfit = profitPerShare.multiply(p.getShares())
                        .setScale(2, RoundingMode.HALF_UP);
                builder.totalProfit(totalProfit);

                // 盈亏比 = (当前价 - 成本价) / 成本价 * 100
                BigDecimal profitPercent = currentPrice.subtract(p.getAvgCost())
                        .divide(p.getAvgCost(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
                builder.profitPercent(profitPercent);
            }
        });

        return builder.build();
    }
}

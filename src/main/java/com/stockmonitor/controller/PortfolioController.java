package com.stockmonitor.controller;

import com.stockmonitor.dto.ApiResponse;
import com.stockmonitor.dto.PortfolioDTO;
import com.stockmonitor.entity.Portfolio;
import com.stockmonitor.service.PortfolioService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 投资组合管理控制器
 * 支持JSON body和URL参数两种方式
 */
@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping
    public ApiResponse<List<PortfolioDTO>> getHoldings() {
        return ApiResponse.success(portfolioService.getSummary());
    }

    @PostMapping("/buy")
    public ApiResponse<Portfolio> buy(@RequestBody Map<String, Object> params) {
        String stockCode = (String) params.get("stockCode");
        BigDecimal shares = new BigDecimal(params.get("shares").toString());
        BigDecimal price = new BigDecimal(params.get("price").toString());
        Portfolio portfolio = portfolioService.buy(stockCode, shares, price);
        return ApiResponse.success("买入成功", portfolio);
    }

    @PostMapping("/sell/{id}")
    public ApiResponse<Portfolio> sell(@PathVariable Long id,
                                        @RequestBody Map<String, Object> params) {
        BigDecimal shares = new BigDecimal(params.get("shares").toString());
        Portfolio portfolio = portfolioService.sell(id, shares);
        if (portfolio == null) {
            return ApiResponse.success("已清仓该股票", null);
        }
        return ApiResponse.success("卖出成功", portfolio);
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> getSummary() {
        return ApiResponse.success(portfolioService.getSummaryStats());
    }
}

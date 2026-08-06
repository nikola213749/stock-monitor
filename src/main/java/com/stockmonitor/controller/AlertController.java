package com.stockmonitor.controller;

import com.stockmonitor.dto.ApiResponse;
import com.stockmonitor.dto.PriceAlertDTO;
import com.stockmonitor.entity.PriceAlert;
import com.stockmonitor.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 价格预警控制器
 */
@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/stock/{stockCode}")
    public ApiResponse<List<PriceAlert>> getAlertsByStock(@PathVariable String stockCode) {
        return ApiResponse.success(alertService.getAlertsByStock(stockCode));
    }

    @GetMapping
    public ApiResponse<List<PriceAlert>> getAllAlerts() {
        return ApiResponse.success(alertService.getEnabledAlerts());
    }

    @PostMapping
    public ApiResponse<PriceAlert> createAlert(@Valid @RequestBody PriceAlertDTO dto) {
        return ApiResponse.success("预警创建成功", alertService.createAlert(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<PriceAlert> updateAlert(@PathVariable Long id,
                                                @RequestBody PriceAlertDTO dto) {
        return ApiResponse.success("预警更新成功", alertService.updateAlert(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAlert(@PathVariable Long id) {
        alertService.deleteAlert(id);
        return ApiResponse.success("删除成功", null);
    }
}

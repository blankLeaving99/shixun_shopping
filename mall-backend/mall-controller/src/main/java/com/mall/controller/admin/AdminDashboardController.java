package com.mall.controller.admin;

import com.mall.common.result.Result;
import com.mall.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "仪表盘")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "获取概览数据")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(dashboardService.getOverview());
    }

    @Operation(summary = "获取销售趋势")
    @GetMapping("/sales-trend")
    public Result<Map<String, Object>> salesTrend(@RequestParam(defaultValue = "7") Integer days) {
        return Result.success(dashboardService.getSalesTrend(days));
    }

    @Operation(summary = "商品排行")
    @GetMapping("/product-rank")
    public Result<List<Map<String, Object>>> productRank() {
        return Result.success(dashboardService.getProductRank());
    }

    @Operation(summary = "用户统计")
    @GetMapping("/user-stats")
    public Result<List<Map<String, Object>>> userStats() {
        return Result.success(dashboardService.getUserStats());
    }

    @Operation(summary = "库存预警")
    @GetMapping("/stock-warning")
    public Result<List<Map<String, Object>>> stockWarning() {
        return Result.success(dashboardService.getStockWarning());
    }

    @Operation(summary = "订单统计")
    @GetMapping("/order-stats")
    public Result<Map<String, Object>> orderStats() {
        return Result.success(dashboardService.getOrderStats());
    }
}

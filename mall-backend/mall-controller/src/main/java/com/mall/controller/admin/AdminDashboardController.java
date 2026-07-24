package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.Order;
import com.mall.model.entity.User;
import com.mall.service.OrderService;
import com.mall.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "仪表盘")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final OrderService orderService;
    private final UserService userService;

    @Operation(summary = "获取概览数据")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        long todayOrders = orderService.count(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, todayStart)
                .le(Order::getCreateTime, todayEnd));
        data.put("todayOrders", todayOrders);

        long newUsers = userService.count(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, todayStart)
                .le(User::getCreateTime, todayEnd));
        data.put("newUsers", newUsers);

        long pendingOrders = orderService.count(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 0));
        data.put("pendingOrders", pendingOrders);

        BigDecimal todaySales = orderService.getTodaySales(todayStart, todayEnd);
        data.put("todaySales", todaySales);

        long waitPay = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 0));
        long waitShip = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 1));
        long waitReceive = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 2));
        long completed = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3));

        data.put("waitPay", waitPay);
        data.put("waitShip", waitShip);
        data.put("waitReceive", waitReceive);
        data.put("completed", completed);

        return Result.success(data);
    }

    @Operation(summary = "获取销售趋势")
    @GetMapping("/sales-trend")
    public Result<Map<String, Object>> salesTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        Map<String, Object> data = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();

        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);

            BigDecimal daySales = orderService.getTodaySales(dayStart, dayEnd);
            labels.add(date.format(DateTimeFormatter.ofPattern("MM-dd")));
            values.add(daySales);
        }

        data.put("labels", labels);
        data.put("values", values);
        return Result.success(data);
    }
}

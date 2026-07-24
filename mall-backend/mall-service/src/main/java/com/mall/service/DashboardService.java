package com.mall.service;

import com.mall.model.entity.Order;
import com.mall.model.entity.Sku;
import com.mall.model.entity.Spu;
import com.mall.model.entity.User;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.SpuMapper;
import com.mall.dao.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderService orderService;
    private final UserService userService;
    private final SpuMapper spuMapper;
    private final SkuMapper skuMapper;
    private final UserMapper userMapper;

    public Map<String, Object> getOverview() {
        Map<String, Object> data = new HashMap<>();
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        data.put("todayOrders", orderService.count(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, todayStart).le(Order::getCreateTime, todayEnd)));
        data.put("newUsers", userService.count(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, todayStart).le(User::getCreateTime, todayEnd)));
        data.put("pendingOrders", orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 0)));
        data.put("todaySales", orderService.getTodaySales(todayStart, todayEnd));

        data.put("waitPay", orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 0)));
        data.put("waitShip", orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 1)));
        data.put("waitReceive", orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 2)));
        data.put("completed", orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3)));

        return data;
    }

    public Map<String, Object> getSalesTrend(Integer days) {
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
        return data;
    }

    public List<Map<String, Object>> getProductRank() {
        List<Spu> spuList = spuMapper.selectList(
            new LambdaQueryWrapper<Spu>().eq(Spu::getStatus, 2)
                .orderByDesc(Spu::getTotalSales).last("LIMIT 10"));
        return spuList.stream().map(spu -> {
            Map<String, Object> map = new HashMap<>();
            map.put("spuId", spu.getId());
            map.put("spuName", spu.getSpuName());
            map.put("totalSales", spu.getTotalSales());
            return map;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getUserStats() {
        LocalDate startDate = LocalDate.now().minusDays(6);
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = startDate.plusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();
            Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().between(User::getCreateTime, start, end));
            Map<String, Object> map = new HashMap<>();
            map.put("date", date.toString());
            map.put("count", count);
            result.add(map);
        }
        return result;
    }

    public List<Map<String, Object>> getStockWarning() {
        List<Sku> lowStockSkus = skuMapper.selectList(
            new LambdaQueryWrapper<Sku>().eq(Sku::getStatus, 1)
                .lt(Sku::getStock, 10).orderByAsc(Sku::getStock).last("LIMIT 20"));
        return lowStockSkus.stream().map(sku -> {
            Map<String, Object> map = new HashMap<>();
            map.put("skuId", sku.getId());
            map.put("skuName", sku.getSkuName());
            map.put("stock", sku.getStock());
            map.put("spuId", sku.getSpuId());
            return map;
        }).collect(Collectors.toList());
    }

    public Map<String, Object> getOrderStats() {
        Map<String, Object> data = new HashMap<>();
        long waitPay = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 0));
        long waitShip = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 1));
        long waitReceive = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 2));
        long completed = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3));
        long cancelled = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 4));
        long refunding = orderService.count(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 5));
        long total = orderService.count();

        data.put("waitPay", waitPay);
        data.put("waitShip", waitShip);
        data.put("waitReceive", waitReceive);
        data.put("completed", completed);
        data.put("cancelled", cancelled);
        data.put("refunding", refunding);
        data.put("total", total);

        if (total > 0) {
            data.put("completionRate", Math.round(completed * 100.0 / total));
            data.put("cancelRate", Math.round(cancelled * 100.0 / total));
        } else {
            data.put("completionRate", 0);
            data.put("cancelRate", 0);
        }

        List<Map<String, Object>> pieData = new ArrayList<>();
        String[] names = {"待付款", "待发货", "待收货", "已完成", "已取消", "退款中"};
        long[] values = {waitPay, waitShip, waitReceive, completed, cancelled, refunding};
        for (int i = 0; i < names.length; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", names[i]);
            item.put("value", values[i]);
            pieData.add(item);
        }
        data.put("pieData", pieData);

        return data;
    }
}

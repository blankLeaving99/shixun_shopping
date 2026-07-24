package com.mall.controller.admin;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.entity.Order;
import com.mall.model.entity.User;
import com.mall.service.OrderService;
import com.mall.service.UserService;
import com.mall.dao.mapper.OrderMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;
    private final OrderMapper orderMapper;

    @Operation(summary = "分页查询用户列表")
    @GetMapping("/page")
    public Result<PageResult<User>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<User> pageParam = new Page<>(page, pageSize);
        var wrapper = new LambdaQueryWrapper<User>();
        wrapper.and(keyword != null && !keyword.isEmpty(), w ->
                        w.like(User::getNickname, keyword)
                                .or().like(User::getUsername, keyword)
                                .or().like(User::getPhone, keyword))
                .eq(status != null, User::getStatus, status)
                .orderByDesc(User::getCreateTime);
        Page<User> result = userService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public Result<User> detail(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @Operation(summary = "新增用户")
    @OperLog(module = "用户管理", operation = "新增用户")
    @PostMapping
    public Result<Void> create(@RequestBody User user) {
        user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
        user.setCreateTime(null);
        user.setUpdateTime(null);
        user.setDeleted(0);
        if (user.getNickname() == null) {
            user.setNickname("用户" + user.getPhone().substring(Math.max(0, user.getPhone().length() - 4)));
        }
        if (user.getGender() == null) user.setGender(0);
        if (user.getLevel() == null) user.setLevel(0);
        if (user.getPoints() == null) user.setPoints(0);
        if (user.getStatus() == null) user.setStatus(1);
        userService.save(user);
        return Result.success();
    }

    @Operation(summary = "更新用户信息")
    @OperLog(module = "用户管理", operation = "修改用户")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody User user) {
        User exist = userService.getById(id);
        if (exist == null) {
            return Result.error(404, "用户不存在");
        }
        user.setId(id);
        user.setPassword(null);
        user.setCreateTime(null);
        user.setUpdateTime(null);
        user.setDeleted(null);
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "重置用户密码")
    @OperLog(module = "用户管理", operation = "重置用户密码")
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String password) {
        User user = new User();
        user.setId(id);
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "更新用户状态")
    @OperLog(module = "用户管理", operation = "启用/停用用户")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "查看用户订单")
    @GetMapping("/{id}/orders")
    public Result<PageResult<Order>> getUserOrders(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Order> pageParam = new Page<>(page, pageSize);
        Page<Order> result = orderMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, id)
                        .orderByDesc(Order::getCreateTime));
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }

    @Operation(summary = "导出用户列表")
    @PostMapping("/export")
    @OperLog(module = "用户管理", operation = "导出用户")
    public Result<List<User>> exportUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        var wrapper = new LambdaQueryWrapper<User>();
        wrapper.and(keyword != null && !keyword.isEmpty(), w ->
                        w.like(User::getNickname, keyword)
                                .or().like(User::getUsername, keyword)
                                .or().like(User::getPhone, keyword))
                .eq(status != null, User::getStatus, status)
                .orderByDesc(User::getCreateTime)
                .last("LIMIT 1000");
        List<User> users = userService.list(wrapper);
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }
}

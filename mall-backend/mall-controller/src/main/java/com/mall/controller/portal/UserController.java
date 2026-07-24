package com.mall.controller.portal;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.dto.PasswordUpdateDTO;
import com.mall.model.dto.UserInfoUpdateDTO;
import com.mall.model.entity.PointsLog;
import com.mall.model.entity.SignInRecord;
import com.mall.model.entity.User;
import com.mall.model.entity.UserPoints;
import com.mall.dao.mapper.PointsLogMapper;
import com.mall.dao.mapper.SignInRecordMapper;
import com.mall.service.UserService;
import com.mall.service.UserPointsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "用户信息接口")
@RestController
@RequestMapping("/api/portal/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserPointsService userPointsService;
    private final PointsLogMapper pointsLogMapper;
    private final SignInRecordMapper signInRecordMapper;

    @Operation(summary = "获取用户信息")
    @GetMapping("/info")
    public Result<User> getUserInfo(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User user = userService.getUserById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @Operation(summary = "修改用户信息")
    @PutMapping("/info")
    @OperLog(module = "用户管理", operation = "修改个人信息")
    public Result<Void> updateUserInfo(Authentication authentication,
                                       @RequestBody UserInfoUpdateDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        userService.updateUserInfo(userId, dto);
        return Result.success();
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    @OperLog(module = "用户管理", operation = "修改密码")
    public Result<Void> updatePassword(Authentication authentication,
                                       @Valid @RequestBody PasswordUpdateDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }

    @Operation(summary = "获取积分信息")
    @GetMapping("/points")
    public Result<UserPoints> getPoints(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        UserPoints points = userPointsService.getOne(
            new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        return Result.success(points);
    }

    @Operation(summary = "积分流水")
    @GetMapping("/points/log")
    public Result<List<PointsLog>> getPointsLog(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        List<PointsLog> logs = pointsLogMapper.selectList(
            new LambdaQueryWrapper<PointsLog>()
                .eq(PointsLog::getUserId, userId)
                .orderByDesc(PointsLog::getCreateTime));
        return Result.success(logs);
    }

    @Operation(summary = "每日签到")
    @PostMapping("/sign")
    public Result<Map<String, Object>> signIn(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        LocalDate today = LocalDate.now();

        SignInRecord todayRecord = signInRecordMapper.selectOne(
            new LambdaQueryWrapper<SignInRecord>()
                .eq(SignInRecord::getUserId, userId)
                .ge(SignInRecord::getCreateTime, LocalDateTime.of(today, LocalTime.MIN))
                .le(SignInRecord::getCreateTime, LocalDateTime.of(today, LocalTime.MAX)));
        if (todayRecord != null) {
            return Result.error(4001, "今日已签到");
        }

        SignInRecord yesterdayRecord = signInRecordMapper.selectOne(
            new LambdaQueryWrapper<SignInRecord>()
                .eq(SignInRecord::getUserId, userId)
                .ge(SignInRecord::getCreateTime, LocalDateTime.of(today.minusDays(1), LocalTime.MIN))
                .le(SignInRecord::getCreateTime, LocalDateTime.of(today.minusDays(1), LocalTime.MAX))
                .orderByDesc(SignInRecord::getCreateTime)
                .last("limit 1"));

        int continuousDays = (yesterdayRecord != null) ? yesterdayRecord.getContinuousDays() + 1 : 1;
        int points = calculateSignPoints(continuousDays);

        SignInRecord record = new SignInRecord();
        record.setUserId(userId);
        record.setContinuousDays(continuousDays);
        record.setPoints(points);
        record.setSource("daily_sign");
        signInRecordMapper.insert(record);

        userPointsService.addPoints(userId, points, "sign", record.getId(), "每日签到+" + points);

        Map<String, Object> result = new HashMap<>();
        result.put("points", points);
        result.put("continuousDays", continuousDays);
        return Result.success(result);
    }

    @Operation(summary = "签到信息")
    @GetMapping("/sign/info")
    public Result<Map<String, Object>> signInInfo(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        LocalDate today = LocalDate.now();

        SignInRecord todayRecord = signInRecordMapper.selectOne(
            new LambdaQueryWrapper<SignInRecord>()
                .eq(SignInRecord::getUserId, userId)
                .ge(SignInRecord::getCreateTime, LocalDateTime.of(today, LocalTime.MIN))
                .le(SignInRecord::getCreateTime, LocalDateTime.of(today, LocalTime.MAX)));

        SignInRecord latestRecord = signInRecordMapper.selectOne(
            new LambdaQueryWrapper<SignInRecord>()
                .eq(SignInRecord::getUserId, userId)
                .orderByDesc(SignInRecord::getCreateTime)
                .last("limit 1"));

        List<SignInRecord> monthRecords = signInRecordMapper.selectList(
            new LambdaQueryWrapper<SignInRecord>()
                .eq(SignInRecord::getUserId, userId)
                .ge(SignInRecord::getCreateTime, LocalDateTime.of(today.withDayOfMonth(1), LocalTime.MIN))
                .le(SignInRecord::getCreateTime, LocalDateTime.of(today, LocalTime.MAX))
                .orderByAsc(SignInRecord::getCreateTime));

        Map<String, Object> result = new HashMap<>();
        result.put("signed", todayRecord != null);
        result.put("continuousDays", latestRecord != null ? latestRecord.getContinuousDays() : 0);
        result.put("todayPoints", todayRecord != null ? todayRecord.getPoints() : 0);
        result.put("signDays", monthRecords.size());
        result.put("signDates", monthRecords.stream()
            .map(r -> r.getCreateTime().toLocalDate().toString())
            .toList());
        return Result.success(result);
    }

    private int calculateSignPoints(int continuousDays) {
        if (continuousDays >= 7) return 20;
        if (continuousDays >= 3) return 15;
        return 10;
    }
}

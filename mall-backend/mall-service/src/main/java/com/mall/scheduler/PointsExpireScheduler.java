package com.mall.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.dao.mapper.UserPointsMapper;
import com.mall.model.entity.UserPoints;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class PointsExpireScheduler {

    private final UserPointsMapper userPointsMapper;

    /**
     * 每天凌晨2点，检查并清理过期积分。
     * 注意：当前 points_log 表无 expireTime 字段，此调度器暂作为占位。
     * 后续如需积分过期功能，需在 points_log 表添加 expire_time 列，
     * 并在获取积分时设置过期时间。
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void checkExpiredPoints() {
        log.info("积分过期检查: 当前系统暂未启用积分过期功能，跳过处理");
    }
}

package com.mall.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.dao.mapper.SeckillSessionMapper;
import com.mall.model.entity.SeckillSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeckillScheduler {

    private final SeckillSessionMapper seckillSessionMapper;

    /** 每分钟检查，自动上架/下架秒杀活动 */
    @Scheduled(cron = "0 * * * * ?")
    public void autoUpDownSessions() {
        LocalDateTime now = LocalDateTime.now();

        // 自动上架：状态为0(未开始)且开始时间已到 → 改为1(进行中)
        int started = seckillSessionMapper.update(null,
            new LambdaQueryWrapper<SeckillSession>()
                .eq(SeckillSession::getStatus, 0)
                .le(SeckillSession::getStartTime, now));
        if (started > 0) {
            log.info("自动上架秒杀活动: {}个", started);
        }

        // 自动下架：状态为1(进行中)且结束时间已过 → 改为2(已结束)
        int ended = seckillSessionMapper.update(null,
            new LambdaQueryWrapper<SeckillSession>()
                .eq(SeckillSession::getStatus, 1)
                .le(SeckillSession::getEndTime, now));
        if (ended > 0) {
            log.info("自动下架秒杀活动: {}个", ended);
        }
    }
}

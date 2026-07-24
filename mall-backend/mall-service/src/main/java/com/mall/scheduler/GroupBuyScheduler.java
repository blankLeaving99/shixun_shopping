package com.mall.scheduler;

import com.mall.service.GroupBuyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GroupBuyScheduler {

    private final GroupBuyService groupBuyService;

    /** 每10分钟处理过期未成团订单 */
    @Scheduled(cron = "0 0/10 * * * ?")
    public void handleExpiredGroups() {
        log.info("开始处理过期团购...");
        groupBuyService.handleExpiredGroups();
        log.info("过期团购处理完成");
    }

    /** 每小时处理24小时未成团的订单 */
    @Scheduled(cron = "0 0 * * * ?")
    public void handleUncompleted24hGroups() {
        log.info("开始处理24小时未成团订单...");
        groupBuyService.handleUncompleted24hGroups();
        log.info("24小时未成团订单处理完成");
    }
}

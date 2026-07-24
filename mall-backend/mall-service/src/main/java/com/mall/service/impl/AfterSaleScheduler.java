package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.dao.mapper.AfterSaleMapper;
import com.mall.model.entity.AfterSale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AfterSaleScheduler {

    private final AfterSaleMapper afterSaleMapper;

    /**
     * 每小时扫描待审核且超过48小时的售后单，自动通过
     */
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void autoApproveExpiredAfterSales() {
        LocalDateTime deadline = LocalDateTime.now().minusHours(48);
        List<AfterSale> expiredList = afterSaleMapper.selectList(
            new LambdaQueryWrapper<AfterSale>()
                .eq(AfterSale::getStatus, 0)
                .lt(AfterSale::getCreateTime, deadline)
        );

        for (AfterSale afterSale : expiredList) {
            log.info("售后单超48小时自动通过: {}", afterSale.getAfterSaleNo());
            afterSale.setStatus(1);
            afterSale.setAdminRemark("超48小时未处理，系统自动通过");
            afterSaleMapper.updateById(afterSale);
        }
    }
}

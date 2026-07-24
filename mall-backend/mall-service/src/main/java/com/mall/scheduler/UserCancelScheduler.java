package com.mall.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mall.dao.mapper.UserCancelMapper;
import com.mall.dao.mapper.UserMapper;
import com.mall.model.entity.User;
import com.mall.model.entity.UserCancel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserCancelScheduler {

    private final UserCancelMapper userCancelMapper;
    private final UserMapper userMapper;

    /** 每天凌晨1点，自动完成超过7天冷静期的注销申请 */
    @Scheduled(cron = "0 0 1 * * ?")
    public void autoCompleteCancel() {
        log.info("开始处理账号注销冷静期...");
        int count = 0;
        var pending = userCancelMapper.selectList(
            new LambdaQueryWrapper<UserCancel>()
                .eq(UserCancel::getStatus, 0)
                .le(UserCancel::getExpireTime, LocalDateTime.now()));

        for (UserCancel cancel : pending) {
            // 冻结用户（设置status=0）
            userMapper.update(null,
                new LambdaUpdateWrapper<User>()
                    .eq(User::getId, cancel.getUserId())
                    .set(User::getStatus, 0));

            // 更新注销状态为已完成(1)
            cancel.setStatus(1);
            userCancelMapper.updateById(cancel);
            count++;
            log.info("自动完成注销: userId={}", cancel.getUserId());
        }
        log.info("账号注销处理完成, 共{}条", count);
    }
}

package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.UserCancelMapper;
import com.mall.model.entity.UserCancel;
import com.mall.service.UserCancelService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserCancelServiceImpl extends ServiceImpl<UserCancelMapper, UserCancel> implements UserCancelService {
    @Override
    public void applyCancel(Long userId) {
        UserCancel existing = this.getOne(new LambdaQueryWrapper<UserCancel>().eq(UserCancel::getUserId, userId).eq(UserCancel::getStatus, 0));
        if (existing != null) throw new BusinessException("已有注销申请在冷静期中");
        UserCancel cancel = new UserCancel();
        cancel.setUserId(userId);
        cancel.setStatus(0);
        cancel.setCancelTime(LocalDateTime.now());
        cancel.setExpireTime(LocalDateTime.now().plusDays(7));
        this.save(cancel);
    }
    @Override
    public void cancelApply(Long userId) {
        UserCancel cancel = this.getOne(new LambdaQueryWrapper<UserCancel>().eq(UserCancel::getUserId, userId).eq(UserCancel::getStatus, 0));
        if (cancel == null) throw new BusinessException("无注销申请");
        this.removeById(cancel.getId());
    }
}

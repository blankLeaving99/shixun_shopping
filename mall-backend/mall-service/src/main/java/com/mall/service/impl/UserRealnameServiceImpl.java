package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.UserRealnameMapper;
import com.mall.model.entity.UserRealname;
import com.mall.service.UserRealnameService;
import org.springframework.stereotype.Service;

@Service
public class UserRealnameServiceImpl extends ServiceImpl<UserRealnameMapper, UserRealname> implements UserRealnameService {
    @Override
    public void applyRealname(Long userId, String realName, String idCard) {
        UserRealname existing = this.getOne(new LambdaQueryWrapper<UserRealname>().eq(UserRealname::getUserId, userId));
        if (existing != null && existing.getStatus() == 1) {
            throw new BusinessException("已实名认证");
        }
        UserRealname realname = new UserRealname();
        realname.setUserId(userId);
        realname.setRealName(realName);
        realname.setIdCard(idCard);
        realname.setStatus(0);
        this.saveOrUpdate(realname);
    }
    @Override
    public void auditRealname(Long id, boolean approved, String reason) {
        UserRealname realname = this.getById(id);
        if (realname == null) throw new BusinessException("认证记录不存在");
        realname.setStatus(approved ? 1 : 2);
        realname.setRejectReason(reason);
        this.updateById(realname);
    }
}

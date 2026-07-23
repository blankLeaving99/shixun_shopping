package com.mall.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.UserCancel;
public interface UserCancelService extends IService<UserCancel> {
    void applyCancel(Long userId);
    void cancelApply(Long userId);
}

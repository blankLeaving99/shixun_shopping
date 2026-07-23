package com.mall.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.UserRealname;
public interface UserRealnameService extends IService<UserRealname> {
    void applyRealname(Long userId, String realName, String idCard);
    void auditRealname(Long id, boolean approved, String reason);
}

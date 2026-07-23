package com.mall.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.UserPoints;
public interface UserPointsService extends IService<UserPoints> {
    void addPoints(Long userId, int points, String source, Long sourceId, String remark);
    void usePoints(Long userId, int points, String source, Long sourceId, String remark);
    UserPoints getUserPoints(Long userId);
}

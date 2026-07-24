package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.PointsLogMapper;
import com.mall.dao.mapper.UserPointsMapper;
import com.mall.model.entity.PointsLog;
import com.mall.model.entity.UserPoints;
import com.mall.service.UserPointsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserPointsServiceImpl extends ServiceImpl<UserPointsMapper, UserPoints> implements UserPointsService {
    private final PointsLogMapper pointsLogMapper;
    @Override
    @Transactional
    public void addPoints(Long userId, int points, String source, Long sourceId, String remark) {
        UserPoints userPoints = this.getOne(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        if (userPoints == null) {
            userPoints = new UserPoints();
            userPoints.setUserId(userId);
            userPoints.setPoints(points);
            userPoints.setTotalEarned(points);
            this.save(userPoints);
        } else {
            userPoints.setPoints(userPoints.getPoints() + points);
            userPoints.setTotalEarned(userPoints.getTotalEarned() + points);
            this.updateById(userPoints);
        }
        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(1);
        log.setPoints(points);
        log.setSource(source);
        log.setSourceId(sourceId);
        log.setRemark(remark);
        pointsLogMapper.insert(log);
    }
    @Override
    @Transactional
    public void usePoints(Long userId, int points, String source, Long sourceId, String remark) {
        UserPoints userPoints = this.getOne(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        if (userPoints == null || userPoints.getPoints() < points) {
            throw new BusinessException("积分不足");
        }
        userPoints.setPoints(userPoints.getPoints() - points);
        userPoints.setTotalUsed(userPoints.getTotalUsed() + points);
        this.updateById(userPoints);
        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(2);
        log.setPoints(points);
        log.setSource(source);
        log.setSourceId(sourceId);
        log.setRemark(remark);
        pointsLogMapper.insert(log);
    }
    @Override
    public UserPoints getUserPoints(Long userId) {
        return this.getOne(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
    }

    @Override
    @Transactional
    public void deductPoints(Long userId, int points, String source, Long orderId) {
        UserPoints userPoints = this.getOne(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        if (userPoints == null || userPoints.getPoints() < points) {
            throw new BusinessException("积分不足");
        }
        userPoints.setPoints(userPoints.getPoints() - points);
        userPoints.setTotalUsed(userPoints.getTotalUsed() + points);
        this.updateById(userPoints);

        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(2);
        log.setPoints(points);
        log.setSource(source);
        log.setSourceId(orderId);
        log.setRemark("订单" + orderId + "积分抵扣");
        pointsLogMapper.insert(log);
    }

    @Override
    @Transactional
    public void refundPoints(Long userId, int points, String source, Long orderId) {
        UserPoints userPoints = this.getOne(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        if (userPoints == null) return;
        userPoints.setPoints(userPoints.getPoints() + points);
        userPoints.setTotalEarned(userPoints.getTotalEarned() + points);
        this.updateById(userPoints);

        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(1);
        log.setPoints(points);
        log.setSource(source);
        log.setSourceId(orderId);
        log.setRemark("订单" + orderId + "积分退回");
        pointsLogMapper.insert(log);
    }
}

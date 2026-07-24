package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.AfterSaleMapper;
import com.mall.dao.mapper.OrderMapper;
import com.mall.model.dto.AfterSaleApplyDTO;
import com.mall.model.entity.AfterSale;
import com.mall.model.entity.Order;
import com.mall.service.AfterSaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AfterSaleServiceImpl extends ServiceImpl<AfterSaleMapper, AfterSale> implements AfterSaleService {

    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public void applyAfterSale(Long userId, AfterSaleApplyDTO dto) {
        // 1. 验证订单存在且属于当前用户
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }

        // 2. 订单必须是已完成状态(status=3)
        if (order.getStatus() != 3) {
            throw new BusinessException("订单状态不支持售后");
        }

        // 3. 必须在完成订单后7天内申请
        if (order.getReceiveTime() == null || order.getReceiveTime().plusDays(7).isBefore(LocalDateTime.now())) {
            throw new BusinessException("已超过售后申请期限(7天)");
        }

        // 4. 检查该订单是否有进行中的售后单
        long count = this.count(new LambdaQueryWrapper<AfterSale>()
                .eq(AfterSale::getOrderId, dto.getOrderId())
                .ne(AfterSale::getStatus, 7)
                .ne(AfterSale::getStatus, 6));
        if (count > 0) {
            throw new BusinessException("该订单已有进行中的售后申请");
        }

        // 5. 生成售后单号
        String afterSaleNo = generateAfterSaleNo();

        // 6. 创建售后单
        AfterSale afterSale = new AfterSale();
        afterSale.setAfterSaleNo(afterSaleNo);
        afterSale.setOrderId(order.getId());
        afterSale.setOrderNo(order.getOrderNo());
        afterSale.setUserId(userId);
        afterSale.setType(dto.getType());
        afterSale.setReason(dto.getReason());
        afterSale.setDescription(dto.getDescription());
        afterSale.setImages(dto.getImages());
        afterSale.setRefundAmount(dto.getRefundAmount());
        afterSale.setStatus(0); // 待审核

        this.save(afterSale);
    }

    @Override
    public List<AfterSale> getUserAfterSaleList(Long userId) {
        return this.list(new LambdaQueryWrapper<AfterSale>()
                .eq(AfterSale::getUserId, userId)
                .orderByDesc(AfterSale::getCreateTime));
    }

    @Override
    public AfterSale getAfterSaleDetail(Long userId, Long id) {
        AfterSale afterSale = this.getById(id);
        if (afterSale == null) {
            throw new BusinessException("售后单不存在");
        }
        if (!afterSale.getUserId().equals(userId)) {
            throw new BusinessException("无权查看此售后单");
        }
        return afterSale;
    }

    @Override
    @Transactional
    public void cancelAfterSale(Long userId, Long id) {
        AfterSale afterSale = this.getById(id);
        if (afterSale == null) {
            throw new BusinessException("售后单不存在");
        }
        if (!afterSale.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此售后单");
        }
        if (afterSale.getStatus() != 0) {
            throw new BusinessException("当前状态不允许取消售后");
        }

        afterSale.setStatus(7); // 已取消
        this.updateById(afterSale);
    }

    @Override
    @Transactional
    public void shipAfterSale(Long userId, Long id, String trackingCompany, String trackingNo) {
        AfterSale afterSale = this.getById(id);
        if (afterSale == null) {
            throw new BusinessException("售后单不存在");
        }
        if (!afterSale.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此售后单");
        }
        if (afterSale.getStatus() != 1) {
            throw new BusinessException("当前状态不允许填写物流信息");
        }

        afterSale.setTrackingNo(trackingCompany + " " + trackingNo);
        afterSale.setStatus(3); // 已寄回
        this.updateById(afterSale);
    }

    // ==================== Admin ====================

    @Override
    public List<AfterSale> getAfterSalePage(Integer status, int page, int pageSize) {
        Page<AfterSale> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<AfterSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, AfterSale::getStatus, status)
                .orderByDesc(AfterSale::getCreateTime);
        Page<AfterSale> result = this.page(pageParam, wrapper);
        return result.getRecords();
    }

    @Override
    @Transactional
    public void auditAfterSale(Long id, boolean approved, String remark) {
        AfterSale afterSale = this.getById(id);
        if (afterSale == null) {
            throw new BusinessException("售后单不存在");
        }
        if (afterSale.getStatus() != 0) {
            throw new BusinessException("当前状态不允许审核");
        }

        if (approved) {
            afterSale.setStatus(1); // 审核通过
        } else {
            afterSale.setStatus(2); // 审核拒绝
        }
        afterSale.setAdminRemark(remark);
        this.updateById(afterSale);
    }

    @Override
    @Transactional
    public void confirmReceive(Long id, String remark) {
        AfterSale afterSale = this.getById(id);
        if (afterSale == null) {
            throw new BusinessException("售后单不存在");
        }
        if (afterSale.getStatus() != 3) {
            throw new BusinessException("当前状态不允许确认收货");
        }

        afterSale.setStatus(4); // 已收货，待退款
        afterSale.setAdminRemark(remark);
        this.updateById(afterSale);
    }

    @Override
    @Transactional
    public void processRefund(Long id, String remark) {
        AfterSale afterSale = this.getById(id);
        if (afterSale == null) {
            throw new BusinessException("售后单不存在");
        }
        if (afterSale.getStatus() != 4) {
            throw new BusinessException("当前状态不允许退款处理");
        }

        afterSale.setStatus(5); // 退款中
        afterSale.setAdminRemark(remark);
        this.updateById(afterSale);
    }

    private String generateAfterSaleNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
        return "AS" + timestamp + random;
    }
}

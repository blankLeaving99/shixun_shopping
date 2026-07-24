package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.result.PageResult;
import com.mall.dao.mapper.ShippingTemplateMapper;
import com.mall.model.entity.ShippingTemplate;
import com.mall.service.ShippingTemplateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ShippingTemplateServiceImpl extends ServiceImpl<ShippingTemplateMapper, ShippingTemplate> implements ShippingTemplateService {

    @Override
    public PageResult<ShippingTemplate> getPage(int page, int pageSize) {
        Page<ShippingTemplate> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<ShippingTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ShippingTemplate::getCreateTime);
        Page<ShippingTemplate> result = this.page(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, pageSize);
    }

    @Override
    @Transactional
    public void createTemplate(ShippingTemplate template) {
        this.save(template);
    }

    @Override
    @Transactional
    public void updateTemplate(ShippingTemplate template) {
        this.updateById(template);
    }

    @Override
    @Transactional
    public void deleteTemplate(Long id) {
        this.removeById(id);
    }

    @Override
    public BigDecimal calculateFreight(Long templateId, int quantity, BigDecimal weight, BigDecimal orderAmount) {
        ShippingTemplate template = this.getById(templateId);
        if (template == null) {
            return BigDecimal.ZERO;
        }

        // 满额免运费
        if (template.getFreeAmount() != null && template.getFreeAmount().compareTo(BigDecimal.ZERO) > 0
                && orderAmount != null && orderAmount.compareTo(template.getFreeAmount()) >= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal fee = template.getFirstFee() != null ? template.getFirstFee() : BigDecimal.ZERO;
        int firstCount = template.getFirstCount() != null ? template.getFirstCount() : 0;
        BigDecimal addFee = template.getAddFee() != null ? template.getAddFee() : BigDecimal.ZERO;

        if (template.getChargeType() != null && template.getChargeType() == 1) {
            // 按件计费
            int extra = Math.max(0, quantity - firstCount);
            fee = fee.add(addFee.multiply(BigDecimal.valueOf(extra)));
        } else if (template.getChargeType() != null && template.getChargeType() == 2) {
            // 按重量计费
            BigDecimal weightVal = weight != null ? weight : BigDecimal.ZERO;
            BigDecimal firstCountBd = BigDecimal.valueOf(firstCount);
            BigDecimal extra = weightVal.subtract(firstCountBd).max(BigDecimal.ZERO);
            fee = fee.add(addFee.multiply(extra));
        }

        return fee;
    }
}

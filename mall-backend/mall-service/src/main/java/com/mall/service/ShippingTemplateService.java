package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.common.result.PageResult;
import com.mall.model.entity.ShippingTemplate;

import java.math.BigDecimal;

public interface ShippingTemplateService extends IService<ShippingTemplate> {

    PageResult<ShippingTemplate> getPage(int page, int pageSize);

    void createTemplate(ShippingTemplate template);

    void updateTemplate(ShippingTemplate template);

    void deleteTemplate(Long id);

    BigDecimal calculateFreight(Long templateId, int quantity, BigDecimal weight, BigDecimal orderAmount);
}

package com.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.ShippingTemplateMapper;
import com.mall.model.entity.ShippingTemplate;
import com.mall.service.ShippingTemplateService;
import org.springframework.stereotype.Service;

@Service
public class ShippingTemplateServiceImpl extends ServiceImpl<ShippingTemplateMapper, ShippingTemplate> implements ShippingTemplateService {
}

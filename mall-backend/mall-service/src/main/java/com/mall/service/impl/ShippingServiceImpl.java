package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.ShippingRegionMapper;
import com.mall.dao.mapper.ShippingTemplateMapper;
import com.mall.model.entity.ShippingRegion;
import com.mall.model.entity.ShippingTemplate;
import com.mall.service.ShippingService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingServiceImpl extends ServiceImpl<ShippingTemplateMapper, ShippingTemplate>
        implements ShippingService {

    private final ShippingRegionMapper shippingRegionMapper;
    private final ObjectMapper objectMapper;

    @Override
    public BigDecimal calculateShipping(Long templateId, String province,
                                         int totalQuantity, int totalWeight, int totalVolume,
                                         BigDecimal orderAmount) {
        ShippingTemplate template = this.getById(templateId);
        if (template == null || template.getStatus() != 1) {
            throw new BusinessException("运费模板不存在或已禁用");
        }

        if (template.getFreeAmount() != null && template.getFreeAmount().compareTo(BigDecimal.ZERO) > 0
                && orderAmount.compareTo(template.getFreeAmount()) >= 0) {
            return BigDecimal.ZERO;
        }

        if (isNotDeliverable(templateId, province)) {
            throw new BusinessException("该地区暂不支持配送");
        }

        if (isFreeShipping(templateId, province, orderAmount)) {
            return BigDecimal.ZERO;
        }

        int extraFee = getRegionExtraFee(templateId, province);

        BigDecimal totalFee;
        switch (template.getChargeType()) {
            case 1:
                totalFee = calculateByQuantity(template, totalQuantity);
                break;
            case 2:
                totalFee = calculateByWeight(template, totalWeight);
                break;
            case 3:
                totalFee = calculateByVolume(template, totalVolume);
                break;
            default:
                throw new BusinessException("未知的计费方式");
        }

        totalFee = totalFee.add(BigDecimal.valueOf(extraFee));

        if (totalFee.compareTo(BigDecimal.ZERO) < 0) {
            totalFee = BigDecimal.ZERO;
        }

        return totalFee.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateByQuantity(ShippingTemplate template, int quantity) {
        if (quantity <= 0) return BigDecimal.ZERO;

        int firstCount = template.getFirstCount() != null ? template.getFirstCount() : 1;
        BigDecimal firstFee = template.getFirstFee() != null ? template.getFirstFee() : BigDecimal.ZERO;
        BigDecimal addFee = template.getAddFee() != null ? template.getAddFee() : BigDecimal.ZERO;
        int addCount = template.getAddCount() != null ? template.getAddCount() : 1;

        if (quantity <= firstCount) {
            return firstFee;
        }

        int additional = quantity - firstCount;
        int additionalGroups = (int) Math.ceil((double) additional / addCount);

        return firstFee.add(addFee.multiply(BigDecimal.valueOf(additionalGroups)));
    }

    private BigDecimal calculateByWeight(ShippingTemplate template, int totalWeightGram) {
        if (totalWeightGram <= 0) return BigDecimal.ZERO;

        int firstWeight = template.getFirstCount() != null ? template.getFirstCount() : 1000;
        BigDecimal firstFee = template.getFirstFee() != null ? template.getFirstFee() : BigDecimal.ZERO;
        BigDecimal addFee = template.getAddFee() != null ? template.getAddFee() : BigDecimal.ZERO;
        int addWeight = template.getAddCount() != null ? template.getAddCount() : 1000;

        if (totalWeightGram <= firstWeight) {
            return firstFee;
        }

        int additional = totalWeightGram - firstWeight;
        int additionalGroups = (int) Math.ceil((double) additional / addWeight);

        return firstFee.add(addFee.multiply(BigDecimal.valueOf(additionalGroups)));
    }

    private BigDecimal calculateByVolume(ShippingTemplate template, int totalVolumeCm3) {
        if (totalVolumeCm3 <= 0) return BigDecimal.ZERO;

        int firstVolume = template.getFirstCount() != null ? template.getFirstCount() : 6000;
        BigDecimal firstFee = template.getFirstFee() != null ? template.getFirstFee() : BigDecimal.ZERO;
        BigDecimal addFee = template.getAddFee() != null ? template.getAddFee() : BigDecimal.ZERO;
        int addVolume = template.getAddCount() != null ? template.getAddCount() : 6000;

        if (totalVolumeCm3 <= firstVolume) {
            return firstFee;
        }

        int additional = totalVolumeCm3 - firstVolume;
        int additionalGroups = (int) Math.ceil((double) additional / addVolume);

        return firstFee.add(addFee.multiply(BigDecimal.valueOf(additionalGroups)));
    }

    @Override
    public List<ShippingTemplate> getAllTemplates() {
        return this.list(new LambdaQueryWrapper<ShippingTemplate>()
            .eq(ShippingTemplate::getStatus, 1)
            .orderByDesc(ShippingTemplate::getCreateTime));
    }

    @Override
    public ShippingTemplate getTemplateDetail(Long templateId) {
        return this.getById(templateId);
    }

    @Override
    public List<ShippingRegion> getTemplateRegions(Long templateId) {
        return shippingRegionMapper.selectList(
            new LambdaQueryWrapper<ShippingRegion>()
                .eq(ShippingRegion::getTemplateId, templateId));
    }

    @Override
    public boolean isFreeShipping(Long templateId, String province, BigDecimal orderAmount) {
        ShippingTemplate template = this.getById(templateId);
        if (template == null) return false;

        if (template.getFreeAmount() != null && template.getFreeAmount().compareTo(BigDecimal.ZERO) > 0
                && orderAmount.compareTo(template.getFreeAmount()) >= 0) {
            return true;
        }

        List<ShippingRegion> regions = getTemplateRegions(templateId);
        for (ShippingRegion region : regions) {
            if (region.getRegionType() == 1) {
                try {
                    List<String> regionList = objectMapper.readValue(region.getRegions(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                    if (regionList.contains(province)) {
                        return true;
                    }
                } catch (JsonProcessingException e) {
                    log.error("解析地区配置失败", e);
                }
            }
        }

        return false;
    }

    @Override
    public boolean isNotDeliverable(Long templateId, String province) {
        List<ShippingRegion> regions = getTemplateRegions(templateId);
        for (ShippingRegion region : regions) {
            if (region.getRegionType() == 2) {
                try {
                    List<String> regionList = objectMapper.readValue(region.getRegions(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                    if (regionList.contains(province)) {
                        return true;
                    }
                } catch (JsonProcessingException e) {
                    log.error("解析地区配置失败", e);
                }
            }
        }
        return false;
    }

    private int getRegionExtraFee(Long templateId, String province) {
        List<ShippingRegion> regions = getTemplateRegions(templateId);
        for (ShippingRegion region : regions) {
            if (region.getRegionType() == 3 && region.getExtraFee() != null) {
                try {
                    List<String> regionList = objectMapper.readValue(region.getRegions(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                    if (regionList.contains(province)) {
                        return region.getExtraFee().intValue();
                    }
                } catch (JsonProcessingException e) {
                    log.error("解析地区配置失败", e);
                }
            }
        }
        return 0;
    }
}

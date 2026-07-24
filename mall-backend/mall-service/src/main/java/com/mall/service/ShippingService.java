package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.ShippingTemplate;
import com.mall.model.entity.ShippingRegion;

import java.math.BigDecimal;
import java.util.List;

public interface ShippingService extends IService<ShippingTemplate> {

    /** 计算运费
     * @param templateId 运费模板ID
     * @param province 省份编码
     * @param totalQuantity 总数量
     * @param totalWeight 总重量(g)
     * @param totalVolume 总体积(cm³)
     * @param orderAmount 订单金额
     * @return 运费金额
     */
    BigDecimal calculateShipping(Long templateId, String province,
                                  int totalQuantity, int totalWeight, int totalVolume,
                                  BigDecimal orderAmount);

    /** 获取所有运费模板 */
    List<ShippingTemplate> getAllTemplates();

    /** 获取运费模板详情 */
    ShippingTemplate getTemplateDetail(Long templateId);

    /** 获取模板的地区配置 */
    List<ShippingRegion> getTemplateRegions(Long templateId);

    /** 判断地区是否包邮 */
    boolean isFreeShipping(Long templateId, String province, BigDecimal orderAmount);

    /** 判断地区是否不配送 */
    boolean isNotDeliverable(Long templateId, String province);
}

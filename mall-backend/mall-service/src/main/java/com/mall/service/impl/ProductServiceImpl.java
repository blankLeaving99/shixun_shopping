package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.SpuMapper;
import com.mall.model.entity.Brand;
import com.mall.model.entity.Sku;
import com.mall.model.entity.Spu;
import com.mall.model.vo.ProductDetailVO;
import com.mall.model.vo.SkuVO;
import com.mall.service.BrandService;
import com.mall.service.ProductService;
import com.mall.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<SpuMapper, Spu> implements ProductService {

    private final SkuMapper skuMapper;
    private final BrandService brandService;

    @Override
    public ProductDetailVO getProductDetail(Long spuId) {
        Spu spu = this.getById(spuId);
        if (spu == null || spu.getStatus() != 2) {
            throw new BusinessException("商品不存在或已下架");
        }

        ProductDetailVO vo = new ProductDetailVO();
        vo.setId(spu.getId());
        vo.setSpuName(spu.getSpuName());
        vo.setSubTitle(spu.getSubTitle());
        vo.setCategoryId(spu.getCategoryId());
        vo.setBrandId(spu.getBrandId());
        vo.setDetailHtml(spu.getDetailHtml());
        vo.setParams(spu.getParams());
        vo.setPriceMin(spu.getPriceMin());
        vo.setPriceMax(spu.getPriceMax());
        vo.setTotalSales(spu.getTotalSales());
        vo.setVideoUrl(spu.getVideoUrl());

        // 获取品牌名称
        Brand brand = brandService.getById(spu.getBrandId());
        if (brand != null) {
            vo.setBrandName(brand.getName());
        }

        // 解析主图
        if (spu.getMainImages() != null && !spu.getMainImages().isEmpty()) {
            String[] images = spu.getMainImages().replace("[", "").replace("]", "")
                    .replace("\"", "").split(",");
            vo.setMainImages(Arrays.stream(images).map(String::trim).collect(Collectors.toList()));
        }

        // 获取SKU列表
        List<Sku> skus = skuMapper.selectList(
                new LambdaQueryWrapper<Sku>()
                        .eq(Sku::getSpuId, spuId)
                        .eq(Sku::getStatus, 1));

        vo.setSkus(skus.stream().map(this::convertToSkuVO).collect(Collectors.toList()));

        // 提取规格键
        if (!skus.isEmpty()) {
            String specs = skus.get(0).getSpecs();
            if (specs != null && !specs.isEmpty()) {
                Map<String, String> specMap = cn.hutool.json.JSONUtil.toBean(specs, Map.class);
                vo.setSpecKeys(new java.util.ArrayList<>(specMap.keySet()));
            }
        }

        return vo;
    }

    private SkuVO convertToSkuVO(Sku sku) {
        SkuVO vo = new SkuVO();
        vo.setId(sku.getId());
        vo.setSkuName(sku.getSkuName());
        vo.setSpecs(sku.getSpecs());
        vo.setPrice(sku.getPrice());
        vo.setOriginalPrice(sku.getOriginalPrice());
        vo.setStock(sku.getStock());
        vo.setSales(sku.getSales());
        vo.setImage(sku.getImage());
        return vo;
    }
}

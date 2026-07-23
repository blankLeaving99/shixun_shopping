package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.Brand;

import java.util.List;

public interface BrandService extends IService<Brand> {

    /**
     * 获取品牌关联的分类ID列表
     */
    List<Long> getBrandCategoryIds(Long brandId);

    /**
     * 关联品牌和分类
     */
    void bindCategories(Long brandId, List<Long> categoryIds);

    /**
     * 取消品牌和分类关联
     */
    void unbindCategories(Long brandId, List<Long> categoryIds);
}

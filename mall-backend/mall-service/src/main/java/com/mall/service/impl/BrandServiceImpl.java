package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.BrandCategoryMapper;
import com.mall.dao.mapper.BrandMapper;
import com.mall.model.entity.Brand;
import com.mall.model.entity.BrandCategory;
import com.mall.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl extends ServiceImpl<BrandMapper, Brand> implements BrandService {

    private final BrandCategoryMapper brandCategoryMapper;

    @Override
    public List<Long> getBrandCategoryIds(Long brandId) {
        return brandCategoryMapper.selectCategoryIdsByBrandId(brandId);
    }

    @Override
    @Transactional
    public void bindCategories(Long brandId, List<Long> categoryIds) {
        // 先删除原有关联
        brandCategoryMapper.delete(new LambdaQueryWrapper<BrandCategory>()
                .eq(BrandCategory::getBrandId, brandId));

        // 批量插入新关联
        for (Long categoryId : categoryIds) {
            BrandCategory bc = new BrandCategory();
            bc.setBrandId(brandId);
            bc.setCategoryId(categoryId);
            brandCategoryMapper.insert(bc);
        }
    }

    @Override
    @Transactional
    public void unbindCategories(Long brandId, List<Long> categoryIds) {
        brandCategoryMapper.delete(new LambdaQueryWrapper<BrandCategory>()
                .eq(BrandCategory::getBrandId, brandId)
                .in(BrandCategory::getCategoryId, categoryIds));
    }
}

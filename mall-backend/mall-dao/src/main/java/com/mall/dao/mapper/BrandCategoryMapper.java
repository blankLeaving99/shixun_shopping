package com.mall.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.model.entity.BrandCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BrandCategoryMapper extends BaseMapper<BrandCategory> {

    @Select("SELECT category_id FROM brand_category WHERE brand_id = #{brandId}")
    List<Long> selectCategoryIdsByBrandId(@Param("brandId") Long brandId);
}

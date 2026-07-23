package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.Spu;
import com.mall.model.vo.ProductDetailVO;

public interface ProductService extends IService<Spu> {

    ProductDetailVO getProductDetail(Long spuId);
}

package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.common.result.PageResult;
import com.mall.model.entity.SeckillSession;
import com.mall.model.entity.SeckillProduct;
import com.mall.model.dto.SeckillProductDTO;

import java.util.List;
import java.util.Map;

public interface SeckillService extends IService<SeckillSession> {

    PageResult<SeckillSession> getSessionPage(int page, int pageSize);

    void createSession(SeckillSession session);

    void addSeckillProduct(SeckillProductDTO dto);

    List<SeckillProduct> getSeckillProducts(Long sessionId);

    List<Map<String, Object>> getActiveSeckills();

    Map<String, Object> seckillBuy(Long userId, Long seckillProductId);
}

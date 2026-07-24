package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.common.result.PageResult;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.SpuMapper;
import com.mall.model.dto.SeckillProductDTO;
import com.mall.model.entity.*;
import com.mall.service.SeckillService;
import com.mall.dao.mapper.SeckillProductMapper;
import com.mall.dao.mapper.SeckillSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SeckillServiceImpl extends ServiceImpl<SeckillSessionMapper, SeckillSession> implements SeckillService {

    private final SeckillProductMapper seckillProductMapper;
    private final SkuMapper skuMapper;
    private final SpuMapper spuMapper;
    private final StringRedisTemplate redisTemplate;

    @Override
    public PageResult<SeckillSession> getSessionPage(int page, int pageSize) {
        Page<SeckillSession> pageResult = this.page(new Page<>(page, pageSize),
            new LambdaQueryWrapper<SeckillSession>().orderByDesc(SeckillSession::getCreateTime));
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, pageSize);
    }

    @Override
    @Transactional
    public void createSession(SeckillSession session) {
        this.save(session);
    }

    @Override
    @Transactional
    public void addSeckillProduct(SeckillProductDTO dto) {
        SeckillSession session = this.getById(dto.getSessionId());
        if (session == null) {
            throw new BusinessException("秒杀场次不存在");
        }

        Sku sku = skuMapper.selectById(dto.getSkuId());
        if (sku == null) {
            throw new BusinessException("商品不存在");
        }

        if (dto.getSeckillPrice().compareTo(sku.getPrice()) >= 0) {
            throw new BusinessException("秒杀价必须低于原价");
        }

        SeckillProduct sp = new SeckillProduct();
        sp.setSessionId(dto.getSessionId());
        sp.setSpuId(dto.getSpuId());
        sp.setSkuId(dto.getSkuId());
        sp.setSeckillPrice(dto.getSeckillPrice());
        sp.setSeckillStock(dto.getSeckillStock());
        sp.setLockedStock(0);
        sp.setLimitCount(dto.getLimitCount());
        sp.setStatus(1);
        seckillProductMapper.insert(sp);

        String stockKey = "seckill:stock:" + sp.getId();
        redisTemplate.opsForValue().set(stockKey, String.valueOf(dto.getSeckillStock()));
    }

    @Override
    public List<SeckillProduct> getSeckillProducts(Long sessionId) {
        return seckillProductMapper.selectList(
            new LambdaQueryWrapper<SeckillProduct>()
                .eq(SeckillProduct::getSessionId, sessionId)
                .eq(SeckillProduct::getStatus, 1));
    }

    @Override
    public List<Map<String, Object>> getActiveSeckills() {
        LocalDateTime now = LocalDateTime.now();
        List<SeckillSession> sessions = this.list(
            new LambdaQueryWrapper<SeckillSession>()
                .eq(SeckillSession::getStatus, 1)
                .le(SeckillSession::getStartTime, now)
                .ge(SeckillSession::getEndTime, now));

        List<Map<String, Object>> result = new ArrayList<>();
        for (SeckillSession session : sessions) {
            List<SeckillProduct> products = getSeckillProducts(session.getId());
            for (SeckillProduct sp : products) {
                Map<String, Object> map = new HashMap<>();
                map.put("sessionId", session.getId());
                map.put("sessionName", session.getName());
                map.put("startTime", session.getStartTime());
                map.put("endTime", session.getEndTime());
                map.put("seckillProductId", sp.getId());
                map.put("spuId", sp.getSpuId());
                map.put("skuId", sp.getSkuId());
                map.put("seckillPrice", sp.getSeckillPrice());
                map.put("seckillStock", sp.getSeckillStock());
                map.put("limitCount", sp.getLimitCount());

                Sku sku = skuMapper.selectById(sp.getSkuId());
                if (sku != null) {
                    map.put("skuName", sku.getSkuName());
                    map.put("skuImage", sku.getImage());
                    map.put("originalPrice", sku.getPrice());
                }

                String stockKey = "seckill:stock:" + sp.getId();
                String stock = redisTemplate.opsForValue().get(stockKey);
                map.put("remainStock", stock != null ? Integer.parseInt(stock) : 0);
                result.add(map);
            }
        }
        return result;
    }

    @Override
    public SeckillProduct getSeckillProductDetail(Long seckillProductId) {
        SeckillProduct sp = seckillProductMapper.selectById(seckillProductId);
        if (sp == null) return null;
        // 补充当前库存
        String stockKey = "seckill:stock:" + sp.getId();
        String stock = redisTemplate.opsForValue().get(stockKey);
        if (stock != null) {
            sp.setSeckillStock(Integer.parseInt(stock));
        }
        return sp;
    }

    @Override
    public Map<String, Object> seckillBuy(Long userId, Long seckillProductId) {
        String userKey = "seckill:user:" + userId + ":" + seckillProductId;
        // Atomic SETNX: claim the user slot before doing any work
        Boolean alreadyPurchased = redisTemplate.opsForValue().setIfAbsent(userKey, "1", 24, TimeUnit.HOURS);
        if (!Boolean.TRUE.equals(alreadyPurchased)) {
            throw new BusinessException(2003, "您已参与过该秒杀");
        }

        SeckillProduct sp = seckillProductMapper.selectById(seckillProductId);
        if (sp == null) {
            throw new BusinessException("秒杀商品不存在");
        }

        SeckillSession session = this.getById(sp.getSessionId());
        LocalDateTime now = LocalDateTime.now();
        if (session == null || now.isBefore(session.getStartTime()) || now.isAfter(session.getEndTime())) {
            throw new BusinessException(5001, "秒杀未开始或已结束");
        }

        String stockKey = "seckill:stock:" + seckillProductId;
        String luaScript = "local stock = tonumber(redis.call('get', KEYS[1])) " +
            "if stock == nil then return -1 end " +
            "if stock < tonumber(ARGV[1]) then return 0 end " +
            "redis.call('decrby', KEYS[1], ARGV[1]) " +
            "return 1";
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(luaScript, Long.class);
        Long result = redisTemplate.execute(redisScript, List.of(stockKey), "1");

        if (result == null || result == -1) {
            // Rollback user key since stock check failed
            redisTemplate.delete(userKey);
            throw new BusinessException(5002, "秒杀商品不存在或库存异常");
        }
        if (result == 0) {
            // Rollback user key since stock is exhausted
            redisTemplate.delete(userKey);
            throw new BusinessException(5002, "已抢完");
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("seckillProductId", seckillProductId);
        resultMap.put("seckillPrice", sp.getSeckillPrice());
        resultMap.put("skuId", sp.getSkuId());
        resultMap.put("spuId", sp.getSpuId());
        return resultMap;
    }

    @Override
    @Transactional
    public void updateSession(SeckillSession session) {
        this.updateById(session);
    }

    @Override
    @Transactional
    public void deleteSession(Long id) {
        // 删除场次下的秒杀商品
        seckillProductMapper.delete(
            new LambdaQueryWrapper<SeckillProduct>()
                .eq(SeckillProduct::getSessionId, id));
        this.removeById(id);
    }

    @Override
    @Transactional
    public void updateSeckillProduct(SeckillProduct product) {
        seckillProductMapper.updateById(product);
        // 更新Redis库存
        if (product.getSeckillStock() != null) {
            String stockKey = "seckill:stock:" + product.getId();
            redisTemplate.opsForValue().set(stockKey, String.valueOf(product.getSeckillStock()));
        }
    }

    @Override
    @Transactional
    public void deleteSeckillProduct(Long id) {
        seckillProductMapper.deleteById(id);
        // 清除Redis库存
        String stockKey = "seckill:stock:" + id;
        redisTemplate.delete(stockKey);
    }
}

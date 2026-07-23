package com.mall.common.constant;

/**
 * Redis Key常量
 */
public interface RedisKey {

    String TOKEN_PREFIX = "token:";
    String CART_PREFIX = "cart:";
    String STOCK_PREFIX = "stock:";
    String CAPTCHA_PREFIX = "captcha:";
    String ORDER_LOCK_PREFIX = "order:lock:";
    String SECKILL_PREFIX = "seckill:";
}

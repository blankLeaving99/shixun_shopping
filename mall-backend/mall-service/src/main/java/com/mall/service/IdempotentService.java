package com.mall.service;

public interface IdempotentService {

    /**
     * 获取幂等Token
     */
    String getToken(String businessKey);

    /**
     * 校验并删除Token
     */
    boolean checkToken(String businessKey, String token);
}

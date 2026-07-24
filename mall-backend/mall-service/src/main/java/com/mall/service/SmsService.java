package com.mall.service;

public interface SmsService {
    void sendSms(String phone, String code, String type);
    boolean verifyCode(String phone, String code, String type);
}

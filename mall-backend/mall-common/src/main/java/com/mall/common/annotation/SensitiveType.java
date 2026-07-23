package com.mall.common.annotation;

/**
 * 敏感数据类型枚举
 */
public enum SensitiveType {

    /** 手机号：138****8888 */
    PHONE,

    /** 身份证：110***********1234 */
    ID_CARD,

    /** 邮箱：t***@example.com */
    EMAIL,

    /** 银行卡：6222 **** **** 1234 */
    BANK_CARD,

    /** 姓名：张* */
    NAME
}

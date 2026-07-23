package com.mall.common.constant;

/**
 * 错误码常量
 */
public interface ErrorCode {

    int SUCCESS = 200;
    int BAD_REQUEST = 400;
    int UNAUTHORIZED = 401;
    int FORBIDDEN = 403;
    int NOT_FOUND = 404;
    int SERVER_ERROR = 500;

    // 用户模块 1xxx
    int USER_NOT_FOUND = 1001;
    int PASSWORD_ERROR = 1002;
    int USER_DISABLED = 1003;
    int PHONE_EXISTS = 1004;
    int USERNAME_EXISTS = 1005;

    // 商品模块 2xxx
    int PRODUCT_NOT_FOUND = 2001;
    int STOCK_NOT_ENOUGH = 2002;
    int CATEGORY_NOT_FOUND = 2003;

    // 订单模块 3xxx
    int ORDER_NOT_FOUND = 3001;
    int ORDER_STATUS_ERROR = 3002;
    int ORDER_TIMEOUT = 3003;

    // 支付模块 4xxx
    int PAY_FAILED = 4001;
    int COUPON_INVALID = 4002;
}

package com.mall.common.annotation;

import java.lang.annotation.*;

/**
 * 限流注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /** 限流次数 */
    int count() default 10;

    /** 时间窗口（秒） */
    int period() default 60;

    /** 提示信息 */
    String message() default "请求过于频繁，请稍后再试";
}

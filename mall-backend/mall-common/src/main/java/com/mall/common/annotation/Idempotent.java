package com.mall.common.annotation;

import java.lang.annotation.*;

/**
 * 幂等注解 - 防止重复提交
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /** Token过期时间（秒） */
    long expireSeconds() default 5;
}

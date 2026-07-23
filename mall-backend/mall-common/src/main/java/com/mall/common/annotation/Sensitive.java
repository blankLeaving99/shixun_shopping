package com.mall.common.annotation;

import java.lang.annotation.*;

/**
 * 敏感数据脱敏注解
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Sensitive {

    /** 脱敏类型 */
    SensitiveType type() default SensitiveType.PHONE;
}

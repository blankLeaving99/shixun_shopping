package com.mall.security.annotation;

import java.lang.annotation.*;

/**
 * 标记需要商家权限的方法或控制器。
 * 配合 {@link com.mall.security.aspect.ShopPermissionAspect} 使用，
 * 自动从 JWT 中提取商家 ID 并验证是否为当前登录商家本人的数据。
 *
 * <p>使用示例：
 * <pre>
 *   &#64;RequiresShop
 *   public ShopVO getShopInfo() { ... }
 *
 *   &#64;RequiresShop(param = "shopId")
 *   public OrderVO getOrder(&#64;RequestParam Long shopId) { ... }
 * </pre>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresShop {

    /**
     * 方法参数名，用于从请求参数或路径变量中提取商家 ID。
     * 默认值 "shopId"。
     * 如果未指定参数名，则取当前登录用户的 userId 作为商家 ID。
     */
    String param() default "shopId";
}

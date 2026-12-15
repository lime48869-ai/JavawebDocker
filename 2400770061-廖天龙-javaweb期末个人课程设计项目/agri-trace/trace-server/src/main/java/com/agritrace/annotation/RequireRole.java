package com.agritrace.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色权限注解，可标注在 Controller 类或方法上，由 JwtInterceptor 统一校验。
 * 不标注则表示"登录即可访问"。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /** 允许访问的角色编码，任一匹配即放行 */
    String[] value();
}

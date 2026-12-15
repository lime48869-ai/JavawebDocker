package com.agritrace.interceptor;

import com.agritrace.annotation.RequireRole;
import com.agritrace.common.ResultCode;
import com.agritrace.common.UserContext;
import com.agritrace.config.CacheService;
import com.agritrace.entity.SysUser;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.SysUserMapper;
import com.agritrace.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * JWT 认证 + 角色授权拦截器
 * 1. 解析 Authorization 头，写入 ThreadLocal
 * 2. 校验方法/类上的 @RequireRole
 * 3. 请求结束清理 ThreadLocal，避免线程复用导致的数据串号
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final CacheService cacheService;
    private final SysUserMapper userMapper;

    @Value("${agri.jwt.header:Authorization}")
    private String header;

    @Value("${agri.jwt.prefix:Bearer }")
    private String prefix;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = resolveToken(request);
        if (token == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }

        // 退出登录后 Token 进入黑名单，即使未过期也拒绝
        if (cacheService.get("jwt:black:" + token, String.class) != null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }

        Claims claims = jwtUtils.parse(token);
        if (claims == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录已过期，请重新登录");
        }

        Long userId = jwtUtils.getUserId(claims);
        // 角色与账号状态以数据库为准：改角色、停用账号后旧令牌在下一次请求即失效，
        // 不再信任 JWT 内的角色声明（否则撤权要等令牌过期才生效）。
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "账号不存在，请重新登录");
        }
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用，请联系管理员");
        }
        String role = user.getRole();
        UserContext.set(new UserContext.LoginUser(userId, user.getUsername(), null, role));

        if (handler instanceof HandlerMethod handlerMethod) {
            RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
            if (requireRole == null) {
                requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
            }
            if (requireRole != null && !Arrays.asList(requireRole.value()).contains(role)) {
                throw new BusinessException(ResultCode.FORBIDDEN,
                        "当前角色无权执行该操作，需要：" + String.join("/", requireRole.value()));
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String value = request.getHeader(header);
        if (value == null || value.isBlank()) {
            return null;
        }
        String p = prefix == null ? "" : prefix.trim();
        if (!p.isEmpty() && value.startsWith(p)) {
            value = value.substring(p.length()).trim();
        }
        return value.isBlank() ? null : value;
    }
}

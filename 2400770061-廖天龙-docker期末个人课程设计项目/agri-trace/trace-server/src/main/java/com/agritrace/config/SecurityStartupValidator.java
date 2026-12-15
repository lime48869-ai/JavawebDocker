package com.agritrace.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 启动期安全配置检查。
 * <p>
 * 解决的问题：仓库里带着可以直接用的默认密钥，克隆下来就能跑，也就意味着
 * 任何人都能用这套默认密钥签发令牌或冒充内部服务。这里做两件事：
 * <ol>
 *   <li>宽松模式（默认，便于本地开发）：检测到示例密钥时打印告警，不阻断启动；</li>
 *   <li>严格模式（SECURITY_STRICT=true，生产使用）：直接拒绝启动，
 *       并且只报告「哪一项不合格」，不回显密钥内容。</li>
 * </ol>
 */
@Slf4j
@Component
public class SecurityStartupValidator implements InitializingBean {

    /** 仓库中出现过的示例密钥，生产环境禁止使用 */
    private static final Set<String> DEMO_SECRETS = Set.of(
            "agri-trace-platform-jwt-secret-key-2026-gz",
            "agri-trace-order-2026",
            "change-me",
            "changeme",
            "123456");

    private static final int MIN_SECRET_LENGTH = 32;

    @Value("${agri.security.strict:false}")
    private boolean strict;

    @Value("${agri.jwt.secret:}")
    private String jwtSecret;

    @Value("${agri.trace.access.secret:}")
    private String traceAccessSecret;

    @Value("${agri.trace.access.enabled:true}")
    private boolean traceAccessEnabled;

    @Override
    public void afterPropertiesSet() {
        List<String> problems = new ArrayList<>();

        if (jwtSecret == null || jwtSecret.isBlank()) {
            problems.add("JWT_SECRET 未配置");
        } else if (jwtSecret.length() < MIN_SECRET_LENGTH) {
            problems.add("JWT_SECRET 长度不足 " + MIN_SECRET_LENGTH + " 字节");
        } else if (DEMO_SECRETS.contains(jwtSecret)) {
            problems.add("JWT_SECRET 仍是仓库内置示例值");
        }

        if (traceAccessEnabled) {
            if (traceAccessSecret == null || traceAccessSecret.isBlank()) {
                problems.add("TRACE_ACCESS_SECRET 未配置，溯源履历校验将拒绝所有内部服务调用");
            } else if (DEMO_SECRETS.contains(traceAccessSecret)) {
                problems.add("TRACE_ACCESS_SECRET 仍是仓库内置示例值");
            }
        }

        if (problems.isEmpty()) {
            return;
        }
        String message = "安全配置检查未通过：" + String.join("；", problems);
        if (strict) {
            throw new IllegalStateException(message
                    + "。严格模式（SECURITY_STRICT=true）下拒绝启动，请通过环境变量注入随机密钥。");
        }
        log.warn("{}。当前为宽松模式（agri.security.strict=false），仅可用于本地开发。", message);
    }
}

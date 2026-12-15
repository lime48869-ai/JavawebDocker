package com.agritrace.config;

import com.agritrace.entity.SysUser;
import com.agritrace.mapper.SysUserMapper;
import com.agritrace.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * 溯源码访问控制。
 * <p>
 * 溯源码带涂层，只有购买者能刮开。为防止码被拍照传播后任意查询，
 * 完整履历只对以下三类请求开放：
 * <ol>
 *   <li>内部服务调用（校园平台后端，携带 {@code X-Trace-Service} 共享密钥）；</li>
 *   <li>持有购买凭证的查询（校园平台为「订单中包含该溯源码」的用户签发短期票据）；</li>
 *   <li>溯源平台的管理员 / 监管员登录后查询。</li>
 * </ol>
 * 其余请求只返回提示，不下发任何履历数据。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TraceAccessVerifier {

    public static final String HEADER_SERVICE = "X-Trace-Service";
    public static final String HEADER_TICKET = "X-Trace-Ticket";

    private final JwtUtils jwtUtils;
    private final SysUserMapper userMapper;

    /** 关闭后恢复为完全公开查询（仅建议在演示环境使用） */
    @Value("${agri.trace.access.enabled:true}")
    private boolean enabled;

    @Value("${agri.trace.access.secret:}")
    private String secret;

    public boolean allowed(String traceCode, HttpServletRequest request) {
        return verifyChannel(traceCode, request) != null;
    }

    /**
     * 识别并校验本次溯源查询的授权通道，返回通道标识；未授权返回 {@code null}。
     * <ul>
     *   <li>{@code PUBLIC}：关闭访问控制时的开放模式</li>
     *   <li>{@code SERVICE}：校园配送平台后端通过 {@code X-Trace-Service} 内部调用</li>
     *   <li>{@code TICKET}：购买者凭校园平台签发的短期 HMAC 票据访问</li>
     *   <li>{@code STAFF}：溯源平台管理员/监管员登录核验</li>
     * </ul>
     */
    public String verifyChannel(String traceCode, HttpServletRequest request) {
        if (!enabled) {
            return "PUBLIC";
        }
        if (isService(request)) {
            return "SERVICE";
        }
        if (hasValidTicket(traceCode, request)) {
            return "TICKET";
        }
        if (isStaff(request)) {
            return "STAFF";
        }
        return null;
    }

    /** 校园平台后端内部调用 */
    private boolean isService(HttpServletRequest request) {
        // 密钥为空时必须拒绝，否则空 Header 会与空密钥「相等」而直接放行
        if (secret == null || secret.isBlank()) {
            return false;
        }
        String value = request.getHeader(HEADER_SERVICE);
        return value != null && constantEquals(value, secret);
    }

    /**
     * 购买凭证格式：{@code <expireEpochSeconds>.<hmacHex>}
     * 签名内容为 {@code CODE|expire}，有效期由签发方控制（默认 5 分钟）。
     * 同时支持 {@code X-Trace-Ticket} 请求头与 {@code ?ticket=} 查询参数，便于跨系统一键跳转。
     */
    private boolean hasValidTicket(String traceCode, HttpServletRequest request) {
        // 密钥为空时无法可靠验签，直接拒绝（否则空密钥签名可被伪造）
        if (secret == null || secret.isBlank()) {
            return false;
        }
        String ticket = request.getHeader(HEADER_TICKET);
        if (ticket == null || ticket.isBlank()) {
            ticket = request.getParameter("ticket");
        }
        if (ticket == null || ticket.isBlank()) {
            return false;
        }
        String[] parts = ticket.trim().split("\\.");
        if (parts.length != 2) {
            return false;
        }
        try {
            long expire = Long.parseLong(parts[0]);
            if (expire < System.currentTimeMillis() / 1000) {
                return false;
            }
            String expected = sign(normalize(traceCode) + "|" + expire);
            return constantEquals(expected, parts[1]);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** 溯源平台内部账号（管理员/监管员）可直接查看完整履历 */
    private boolean isStaff(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return false;
        }
        try {
            Claims claims = jwtUtils.parse(auth.substring(7));
            // 以数据库角色为准：否则被降级或停用的账号在令牌过期前仍能读完整履历，
            // 这条公开入口会成为绕开拦截器的后门
            SysUser user = userMapper.selectById(jwtUtils.getUserId(claims));
            if (user == null || (user.getStatus() != null && user.getStatus() == 1)) {
                return false;
            }
            String role = user.getRole();
            return "ADMIN".equals(role) || "REGULATOR".equals(role);
        } catch (Exception e) {
            return false;
        }
    }

    public String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("票据签名失败", e);
        }
    }

    private String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }

    private boolean constantEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < a.length(); i++) {
            diff |= a.charAt(i) ^ b.charAt(i);
        }
        return diff == 0;
    }
}

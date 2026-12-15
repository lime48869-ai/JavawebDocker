package com.agritrace.controller;

import com.agritrace.common.Result;
import com.agritrace.dto.PatrolInspectionDTO;
import com.agritrace.service.PatrolIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 服务间集成入口：不依赖用户登录，凭共享密钥调用。
 * 只做校验与转发，业务逻辑在 PatrolIntegrationService。
 */
@Slf4j
@Tag(name = "08-服务集成", description = "巡检平台推送巡检结果")
@RestController
@RequestMapping("/api/integration")
@RequiredArgsConstructor
public class IntegrationController {

    public static final String HEADER_PATROL = "X-Patrol-Service";

    private final PatrolIntegrationService patrolIntegrationService;

    @Value("${agri.trace.patrol.secret:}")
    private String patrolSecret;

    @Operation(summary = "接收巡检平台的巡检结果")
    @PostMapping("/patrol/inspection")
    public Result<Void> receivePatrolInspection(
            @RequestHeader(value = HEADER_PATROL, required = false) String secret,
            @Valid @RequestBody PatrolInspectionDTO dto) {
        if (!matches(secret, patrolSecret)) {
            log.warn("巡检推送密钥校验失败，来源被拒绝");
            return Result.fail(403, "服务密钥不正确");
        }
        patrolIntegrationService.appendInspection(dto);
        return Result.ok("已记录巡检结果", null);
    }

    /** 常量时间比较，避免通过响应时间逐字节猜测密钥 */
    private boolean matches(String provided, String expected) {
        if (expected == null || expected.isBlank() || provided == null) {
            return false;
        }
        return MessageDigest.isEqual(provided.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8));
    }
}

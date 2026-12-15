package com.agritrace.controller;

import com.agritrace.common.Result;
import com.agritrace.config.TraceAccessVerifier;
import com.agritrace.service.TraceService;
import com.agritrace.utils.QrCodeUtils;
import com.agritrace.vo.BatchVO;
import com.agritrace.vo.TraceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Tag(name = "07-公开溯源", description = "消费者免登录查询")
@RestController
@RequestMapping("/api/trace")
@RequiredArgsConstructor
public class TraceController {

    private final TraceService traceService;
    private final QrCodeUtils qrCodeUtils;
    private final TraceAccessVerifier accessVerifier;

    @Operation(summary = "凭溯源码查询全链路（需购买凭证 / 内部服务 / 监管账号）")
    @GetMapping("/query/{code}")
    public Result<TraceVO> query(@PathVariable String code, HttpServletRequest request) {
        String channel = accessVerifier.verifyChannel(code, request);
        if (channel == null) {
            // 未通过购买校验：不下发任何履历数据，只给查询指引
            TraceVO hint = new TraceVO();
            hint.setTraceCode(code == null ? null : code.trim().toUpperCase());
            hint.setNeedProof(true);
            hint.setMessage("该溯源码需购买后查询。请登录您购买该商品的销售平台，"
                    + "在对应订单中点击溯源码查看完整履历；溯源码印在商品包装上并有涂层覆盖，刮开后即可看到。");
            return Result.ok(hint);
        }
        TraceVO vo = traceService.query(code, clientIp(request));
        vo.setVerifiedBy(channel);
        return Result.ok(vo);
    }

    @Operation(summary = "生成溯源码二维码（PNG，免登录）")
    @GetMapping(value = "/qrcode/{code}", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrcode(@PathVariable String code,
                                         @RequestParam(defaultValue = "300") int size) {
        // 先校验溯源码是否存在，避免为任意字符串生成二维码
        traceService.ensureExists(code);
        byte[] png = qrCodeUtils.generate(code.trim().toUpperCase(), size);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS))
                .body(png);
    }

    @Operation(summary = "最新批次（首页展示）")
    @GetMapping("/hot")
    public Result<List<BatchVO>> hot(@RequestParam(defaultValue = "6") int limit) {
        return Result.ok(traceService.hot(limit));
    }

    /**
     * 兼容 Nginx 反代场景，优先取 X-Forwarded-For
     */
    private String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank()) {
            return ip.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

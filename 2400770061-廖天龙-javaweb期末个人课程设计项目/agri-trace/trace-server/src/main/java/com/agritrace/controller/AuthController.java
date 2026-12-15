package com.agritrace.controller;

import com.agritrace.common.Result;
import com.agritrace.config.CacheService;
import com.agritrace.dto.LoginDTO;
import com.agritrace.dto.RegisterDTO;
import com.agritrace.service.AuthService;
import com.agritrace.utils.JwtUtils;
import com.agritrace.vo.LoginVO;
import com.agritrace.vo.UserVO;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "01-认证", description = "注册、登录、当前用户、退出")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String BLACKLIST_PREFIX = "jwt:black:";

    private final AuthService authService;
    private final JwtUtils jwtUtils;
    private final CacheService cacheService;

    @Operation(summary = "登录获取 JWT")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok("登录成功", authService.login(dto));
    }

    @Operation(summary = "注册账号")
    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok("注册成功，请登录", authService.register(dto));
    }

    @Operation(summary = "获取当前登录用户")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.currentUser());
    }

    @Operation(summary = "退出登录（Token 加入黑名单）")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7).trim();
            Claims claims = jwtUtils.parse(token);
            if (claims != null && claims.getExpiration() != null) {
                long remain = (claims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
                if (remain > 0) {
                    cacheService.put(BLACKLIST_PREFIX + token, "1", remain);
                }
            }
        }
        return Result.ok("已退出登录", null);
    }

    static String blacklistKey(String token) {
        return BLACKLIST_PREFIX + token;
    }
}

package com.agritrace.controller;

import com.agritrace.annotation.RequireRole;
import com.agritrace.common.PageResult;
import com.agritrace.common.Result;
import com.agritrace.dto.PasswordDTO;
import com.agritrace.dto.UserQuery;
import com.agritrace.dto.UserUpdateDTO;
import com.agritrace.service.UserService;
import com.agritrace.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "02-用户管理", description = "用户分页、启禁用、个人资料、修改密码")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "用户分页查询（管理员）")
    @GetMapping
    @RequireRole("ADMIN")
    public Result<PageResult<UserVO>> page(UserQuery query) {
        return Result.ok(userService.page(query));
    }

    @Operation(summary = "用户详情（管理员）")
    @GetMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<UserVO> detail(@PathVariable Long id) {
        return Result.ok(userService.detail(id));
    }

    @Operation(summary = "启用/禁用用户（管理员）")
    @PutMapping("/{id}/status")
    @RequireRole("ADMIN")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.ok();
    }

    @Operation(summary = "授予/变更角色（管理员，公开注册不再允许自选经营与监管角色）")
    @PutMapping("/{id}/role")
    @RequireRole("ADMIN")
    public Result<Void> updateRole(@PathVariable Long id, @RequestParam String role) {
        userService.updateRole(id, role);
        return Result.ok("角色已更新", null);
    }

    @Operation(summary = "重置密码为 123456（管理员）")
    @PutMapping("/{id}/reset-password")
    @RequireRole("ADMIN")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.ok("密码已重置为 123456", null);
    }

    @Operation(summary = "修改个人资料")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UserUpdateDTO dto) {
        userService.updateProfile(dto);
        return Result.ok("资料已更新", null);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordDTO dto) {
        userService.changePassword(dto);
        return Result.ok("密码修改成功，请重新登录", null);
    }
}

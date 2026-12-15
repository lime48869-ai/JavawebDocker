package com.agritrace.controller;

import com.agritrace.annotation.RequireRole;
import com.agritrace.common.Result;
import com.agritrace.dto.BaseDTO;
import com.agritrace.entity.FarmBase;
import com.agritrace.service.BaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "03-基地管理", description = "种植基地 CRUD")
@RestController
@RequestMapping("/api/bases")
@RequiredArgsConstructor
public class BaseController {

    private final BaseService baseService;

    @Operation(summary = "基地列表（农户仅见自己的基地）")
    @GetMapping
    public Result<List<FarmBase>> list(@RequestParam(required = false) String keyword) {
        return Result.ok(baseService.list(keyword));
    }

    @Operation(summary = "基地详情")
    @GetMapping("/{id}")
    public Result<FarmBase> detail(@PathVariable Long id) {
        return Result.ok(baseService.detail(id));
    }

    @Operation(summary = "新建基地")
    @PostMapping
    @RequireRole({"FARMER", "ADMIN"})
    public Result<Long> create(@Valid @RequestBody BaseDTO dto) {
        return Result.ok("基地创建成功", baseService.create(dto));
    }

    @Operation(summary = "修改基地")
    @PutMapping("/{id}")
    @RequireRole({"FARMER", "ADMIN"})
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody BaseDTO dto) {
        dto.setId(id);
        baseService.update(dto);
        return Result.ok("基地已更新", null);
    }

    @Operation(summary = "删除基地")
    @DeleteMapping("/{id}")
    @RequireRole({"FARMER", "ADMIN"})
    public Result<Void> delete(@PathVariable Long id) {
        baseService.delete(id);
        return Result.ok("基地已删除", null);
    }
}

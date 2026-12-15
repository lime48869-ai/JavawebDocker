package com.agritrace.controller;

import com.agritrace.annotation.RequireRole;
import com.agritrace.common.PageResult;
import com.agritrace.common.Result;
import com.agritrace.dto.*;
import com.agritrace.service.BatchService;
import com.agritrace.vo.BatchDetailVO;
import com.agritrace.vo.BatchVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Tag(name = "06-批次管理", description = "创建批次、状态机推进、质检、物流、召回")
@RestController
@RequestMapping("/api/batches")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @Operation(summary = "批次分页（动态条件 + 数据权限）")
    @GetMapping
    @RequireRole({"ENTERPRISE", "FARMER", "REGULATOR", "ADMIN"})
    public Result<PageResult<BatchVO>> page(BatchQuery query) {
        return Result.ok(batchService.page(query));
    }

    @Operation(summary = "批次详情（含环节时间线、质检、物流）")
    @GetMapping("/{id}")
    @RequireRole({"ENTERPRISE", "FARMER", "REGULATOR", "ADMIN"})
    public Result<BatchDetailVO> detail(@PathVariable Long id) {
        return Result.ok(batchService.detail(id));
    }

    @Operation(summary = "创建批次并生成溯源码")
    @PostMapping
    @RequireRole({"ENTERPRISE", "ADMIN"})
    public Result<BatchDetailVO> create(@Valid @RequestBody BatchCreateDTO dto) {
        return Result.ok("批次创建成功", batchService.create(dto));
    }

    @Operation(summary = "推进环节（事务）")
    @PostMapping("/{id}/advance")
    @RequireRole({"ENTERPRISE", "FARMER", "REGULATOR", "ADMIN"})
    public Result<BatchDetailVO> advance(@PathVariable Long id, @Valid @RequestBody AdvanceDTO dto) {
        return Result.ok("环节已推进", batchService.advance(id, dto));
    }

    @Operation(summary = "召回批次（监管员）")
    @PostMapping("/{id}/recall")
    @RequireRole("REGULATOR")
    public Result<Void> recall(@PathVariable Long id, @Valid @RequestBody RecallDTO dto) {
        batchService.recall(id, dto);
        return Result.ok("批次已召回", null);
    }

    @Operation(summary = "提交质检报告（监管员）")
    @PostMapping("/{id}/inspections")
    @RequireRole("REGULATOR")
    public Result<Void> addInspection(@PathVariable Long id, @Valid @RequestBody InspectionDTO dto) {
        batchService.addInspection(id, dto);
        return Result.ok("质检报告已提交", null);
    }

    @Operation(summary = "登记物流")
    @PostMapping("/{id}/logistics")
    @RequireRole({"ENTERPRISE", "ADMIN"})
    public Result<Void> addLogistics(@PathVariable Long id, @Valid @RequestBody LogisticsDTO dto) {
        batchService.addLogistics(id, dto);
        return Result.ok("物流信息已登记", null);
    }

    @Operation(summary = "导出批次 CSV（按筛选条件与数据权限）")
    @GetMapping("/export")
    @RequireRole({"ENTERPRISE", "FARMER", "REGULATOR", "ADMIN"})
    public void export(BatchQuery query, HttpServletResponse response) throws IOException {
        String csv = batchService.exportCsv(query);
        String fileName = URLEncoder.encode("批次列表.csv", StandardCharsets.UTF_8);
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
        response.getWriter().write(csv);
    }

    @Operation(summary = "删除草稿批次")
    @DeleteMapping("/{id}")
    @RequireRole({"ENTERPRISE", "ADMIN"})
    public Result<Void> delete(@PathVariable Long id) {
        batchService.delete(id);
        return Result.ok("批次已删除", null);
    }
}

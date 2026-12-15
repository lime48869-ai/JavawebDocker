package com.agritrace.controller;

import com.agritrace.common.Result;
import com.agritrace.service.DashboardService;
import com.agritrace.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "08-数据看板", description = "批次状态统计、查询量统计")
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "看板概览")
    @GetMapping("/overview")
    public Result<DashboardVO> overview() {
        return Result.ok(dashboardService.overview());
    }
}

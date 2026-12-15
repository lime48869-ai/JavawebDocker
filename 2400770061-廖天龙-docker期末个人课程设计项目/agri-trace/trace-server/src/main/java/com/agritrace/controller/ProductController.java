package com.agritrace.controller;

import com.agritrace.annotation.RequireRole;
import com.agritrace.common.PageResult;
import com.agritrace.common.Result;
import com.agritrace.dto.ProductDTO;
import com.agritrace.dto.ProductQuery;
import com.agritrace.service.ProductService;
import com.agritrace.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "05-产品管理", description = "产品 CRUD、上下架、数据权限")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "产品分页（多条件 + 数据权限）")
    @GetMapping
    public Result<PageResult<ProductVO>> page(ProductQuery query) {
        return Result.ok(productService.page(query));
    }

    @Operation(summary = "产品详情")
    @GetMapping("/{id}")
    public Result<ProductVO> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id));
    }

    @Operation(summary = "新建产品")
    @PostMapping
    @RequireRole({"ENTERPRISE", "ADMIN"})
    public Result<Long> create(@Valid @RequestBody ProductDTO dto) {
        return Result.ok("产品创建成功", productService.create(dto));
    }

    @Operation(summary = "修改产品")
    @PutMapping("/{id}")
    @RequireRole({"ENTERPRISE", "ADMIN"})
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        dto.setId(id);
        productService.update(dto);
        return Result.ok("产品已更新", null);
    }

    @Operation(summary = "删除产品")
    @DeleteMapping("/{id}")
    @RequireRole({"ENTERPRISE", "ADMIN"})
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.ok("产品已删除", null);
    }

    @Operation(summary = "上架/下架")
    @PutMapping("/{id}/status")
    @RequireRole({"ENTERPRISE", "ADMIN"})
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        productService.updateStatus(id, status);
        return Result.ok("状态已更新", null);
    }
}

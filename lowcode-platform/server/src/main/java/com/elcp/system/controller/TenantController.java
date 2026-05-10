package com.elcp.system.controller;

import com.elcp.common.PageResult;
import com.elcp.common.Result;
import com.elcp.system.dto.TenantDTO;
import com.elcp.system.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "租户管理", description = "Tenant Management API")
@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @Operation(summary = "分页查询租户列表")
    @GetMapping
    public Result<PageResult<TenantDTO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(tenantService.list(keyword, status, page, size));
    }

    @Operation(summary = "根据ID查询租户")
    @GetMapping("/{id}")
    public Result<TenantDTO> getById(@PathVariable Long id) {
        return Result.success(tenantService.getById(id));
    }

    @Operation(summary = "创建租户")
    @PostMapping
    public Result<TenantDTO> create(@Valid @RequestBody TenantDTO dto) {
        return Result.success(tenantService.create(dto));
    }

    @Operation(summary = "更新租户")
    @PutMapping("/{id}")
    public Result<TenantDTO> update(@PathVariable Long id, @RequestBody TenantDTO dto) {
        return Result.success(tenantService.update(id, dto));
    }

    @Operation(summary = "删除租户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tenantService.delete(id);
        return Result.success();
    }
}

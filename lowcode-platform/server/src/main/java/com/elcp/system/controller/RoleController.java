package com.elcp.system.controller;

import com.elcp.common.PageResult;
import com.elcp.common.Result;
import com.elcp.system.dto.RoleDTO;
import com.elcp.system.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "角色管理", description = "Role Management API")
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "分页查询角色列表")
    @GetMapping
    public Result<PageResult<RoleDTO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(roleService.list(keyword, status, tenantId, page, size));
    }

    @Operation(summary = "根据ID查询角色")
    @GetMapping("/{id}")
    public Result<RoleDTO> getById(@PathVariable Long id) {
        return Result.success(roleService.getById(id));
    }

    @Operation(summary = "创建角色")
    @PostMapping
    public Result<RoleDTO> create(@Valid @RequestBody RoleDTO dto) {
        return Result.success(roleService.create(dto));
    }

    @Operation(summary = "更新角色")
    @PutMapping("/{id}")
    public Result<RoleDTO> update(@PathVariable Long id, @RequestBody RoleDTO dto) {
        return Result.success(roleService.update(id, dto));
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success();
    }
}

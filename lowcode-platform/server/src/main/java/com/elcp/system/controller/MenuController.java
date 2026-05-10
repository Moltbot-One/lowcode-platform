package com.elcp.system.controller;

import com.elcp.common.Result;
import com.elcp.system.dto.MenuDTO;
import com.elcp.system.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "菜单管理", description = "Menu Management API")
@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @Operation(summary = "获取菜单树")
    @GetMapping("/tree")
    public Result<List<MenuDTO>> getMenuTree(@RequestParam(required = false) Long tenantId) {
        return Result.success(menuService.getMenuTree(tenantId));
    }

    @Operation(summary = "根据角色ID获取菜单树")
    @GetMapping("/tree/by-roles")
    public Result<List<MenuDTO>> getMenuTreeByRoles(@RequestParam List<Long> roleIds) {
        return Result.success(menuService.getMenuTreeByRoleIds(roleIds));
    }
}

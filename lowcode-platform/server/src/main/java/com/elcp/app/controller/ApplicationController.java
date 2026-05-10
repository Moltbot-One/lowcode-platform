package com.elcp.app.controller;

import com.elcp.app.dto.ApplicationDTO;
import com.elcp.app.dto.VersionDTO;
import com.elcp.app.service.ApplicationService;
import com.elcp.common.PageResult;
import com.elcp.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "应用管理", description = "Application Management API")
@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @Operation(summary = "分页查询应用列表")
    @GetMapping
    public Result<PageResult<ApplicationDTO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(applicationService.list(keyword, status, tenantId, page, size));
    }

    @Operation(summary = "根据ID查询应用")
    @GetMapping("/{id}")
    public Result<ApplicationDTO> getById(@PathVariable Long id) {
        return Result.success(applicationService.getById(id));
    }

    @Operation(summary = "创建应用")
    @PostMapping
    public Result<ApplicationDTO> create(@Valid @RequestBody ApplicationDTO dto) {
        return Result.success(applicationService.create(dto));
    }

    @Operation(summary = "更新应用")
    @PutMapping("/{id}")
    public Result<ApplicationDTO> update(@PathVariable Long id, @RequestBody ApplicationDTO dto) {
        return Result.success(applicationService.update(id, dto));
    }

    @Operation(summary = "删除应用")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return Result.success();
    }

    @Operation(summary = "发布应用")
    @PostMapping("/{id}/publish")
    public Result<VersionDTO> publish(@PathVariable Long id) {
        return Result.success(applicationService.publish(id));
    }
}

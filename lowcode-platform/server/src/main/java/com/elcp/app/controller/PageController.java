package com.elcp.app.controller;

import com.elcp.app.dto.PageDTO;
import com.elcp.app.service.PageService;
import com.elcp.common.PageResult;
import com.elcp.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "页面管理", description = "Page Management API")
@RestController
@RequestMapping("/api/v1/pages")
@RequiredArgsConstructor
public class PageController {

    private final PageService pageService;

    @Operation(summary = "分页查询页面列表")
    @GetMapping
    public Result<PageResult<PageDTO>> list(
            @RequestParam Long appId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(pageService.list(appId, keyword, page, size));
    }

    @Operation(summary = "根据应用ID查询所有页面")
    @GetMapping("/by-app/{appId}")
    public Result<List<PageDTO>> listByAppId(@PathVariable Long appId) {
        return Result.success(pageService.listByAppId(appId));
    }

    @Operation(summary = "根据ID查询页面")
    @GetMapping("/{id}")
    public Result<PageDTO> getById(@PathVariable Long id) {
        return Result.success(pageService.getById(id));
    }

    @Operation(summary = "创建页面")
    @PostMapping
    public Result<PageDTO> create(@Valid @RequestBody PageDTO dto) {
        return Result.success(pageService.create(dto));
    }

    @Operation(summary = "更新页面")
    @PutMapping("/{id}")
    public Result<PageDTO> update(@PathVariable Long id, @RequestBody PageDTO dto) {
        return Result.success(pageService.update(id, dto));
    }

    @Operation(summary = "删除页面")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        pageService.delete(id);
        return Result.success();
    }
}

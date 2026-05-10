package com.elcp.data.controller;

import com.elcp.common.PageResult;
import com.elcp.common.Result;
import com.elcp.data.dto.DataModelDTO;
import com.elcp.data.service.DataModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据模型管理", description = "Data Model Management API")
@RestController
@RequestMapping("/api/v1/data-models")
@RequiredArgsConstructor
public class DataModelController {

    private final DataModelService dataModelService;

    @Operation(summary = "分页查询数据模型列表")
    @GetMapping
    public Result<PageResult<DataModelDTO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long appId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(dataModelService.list(keyword, status, appId, page, size));
    }

    @Operation(summary = "根据ID查询数据模型")
    @GetMapping("/{id}")
    public Result<DataModelDTO> getById(@PathVariable Long id) {
        return Result.success(dataModelService.getById(id));
    }

    @Operation(summary = "创建数据模型")
    @PostMapping
    public Result<DataModelDTO> create(@Valid @RequestBody DataModelDTO dto) {
        return Result.success(dataModelService.create(dto));
    }

    @Operation(summary = "更新数据模型")
    @PutMapping("/{id}")
    public Result<DataModelDTO> update(@PathVariable Long id, @RequestBody DataModelDTO dto) {
        return Result.success(dataModelService.update(id, dto));
    }

    @Operation(summary = "删除数据模型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dataModelService.delete(id);
        return Result.success();
    }

    @Operation(summary = "发布数据模型")
    @PostMapping("/{id}/publish")
    public Result<DataModelDTO> publish(@PathVariable Long id) {
        return Result.success(dataModelService.publish(id));
    }
}

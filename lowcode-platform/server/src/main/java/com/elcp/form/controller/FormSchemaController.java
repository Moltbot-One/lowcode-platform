package com.elcp.form.controller;

import com.elcp.common.PageResult;
import com.elcp.common.Result;
import com.elcp.form.dto.FormSchemaDTO;
import com.elcp.form.service.FormSchemaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "表单管理", description = "Form Schema Management API")
@RestController
@RequestMapping("/api/v1/form-schemas")
@RequiredArgsConstructor
public class FormSchemaController {

    private final FormSchemaService formSchemaService;

    @Operation(summary = "分页查询表单列表")
    @GetMapping
    public Result<PageResult<FormSchemaDTO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long appId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(formSchemaService.list(keyword, status, appId, page, size));
    }

    @Operation(summary = "根据ID查询表单")
    @GetMapping("/{id}")
    public Result<FormSchemaDTO> getById(@PathVariable Long id) {
        return Result.success(formSchemaService.getById(id));
    }

    @Operation(summary = "创建表单")
    @PostMapping
    public Result<FormSchemaDTO> create(@Valid @RequestBody FormSchemaDTO dto) {
        return Result.success(formSchemaService.create(dto));
    }

    @Operation(summary = "更新表单")
    @PutMapping("/{id}")
    public Result<FormSchemaDTO> update(@PathVariable Long id, @RequestBody FormSchemaDTO dto) {
        return Result.success(formSchemaService.update(id, dto));
    }

    @Operation(summary = "删除表单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        formSchemaService.delete(id);
        return Result.success();
    }
}

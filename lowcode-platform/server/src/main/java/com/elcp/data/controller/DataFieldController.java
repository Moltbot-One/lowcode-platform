package com.elcp.data.controller;

import com.elcp.common.Result;
import com.elcp.data.dto.DataFieldDTO;
import com.elcp.data.service.DataFieldService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "数据字段管理", description = "Data Field Management API")
@RestController
@RequestMapping("/api/v1/data-fields")
@RequiredArgsConstructor
public class DataFieldController {

    private final DataFieldService dataFieldService;

    @Operation(summary = "根据模型ID查询字段列表")
    @GetMapping("/by-model/{modelId}")
    public Result<List<DataFieldDTO>> listByModelId(@PathVariable Long modelId) {
        return Result.success(dataFieldService.listByModelId(modelId));
    }

    @Operation(summary = "根据ID查询字段")
    @GetMapping("/{id}")
    public Result<DataFieldDTO> getById(@PathVariable Long id) {
        return Result.success(dataFieldService.getById(id));
    }

    @Operation(summary = "创建数据字段")
    @PostMapping
    public Result<DataFieldDTO> create(@Valid @RequestBody DataFieldDTO dto) {
        return Result.success(dataFieldService.create(dto));
    }

    @Operation(summary = "更新数据字段")
    @PutMapping("/{id}")
    public Result<DataFieldDTO> update(@PathVariable Long id, @RequestBody DataFieldDTO dto) {
        return Result.success(dataFieldService.update(id, dto));
    }

    @Operation(summary = "删除数据字段")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dataFieldService.delete(id);
        return Result.success();
    }
}

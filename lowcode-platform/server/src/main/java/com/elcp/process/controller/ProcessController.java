package com.elcp.process.controller;

import com.elcp.common.PageResult;
import com.elcp.common.Result;
import com.elcp.process.dto.ProcessDefinitionDTO;
import com.elcp.process.dto.ProcessInstanceDTO;
import com.elcp.process.dto.ProcessTaskDTO;
import com.elcp.process.service.ProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "流程管理", description = "Process Management API")
@RestController
@RequestMapping("/api/v1/process")
@RequiredArgsConstructor
public class ProcessController {

    private final ProcessService processService;

    @Operation(summary = "分页查询流程定义列表")
    @GetMapping("/definitions")
    public Result<PageResult<ProcessDefinitionDTO>> listDefinitions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long appId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(processService.listDefinitions(keyword, status, appId, page, size));
    }

    @Operation(summary = "根据ID查询流程定义")
    @GetMapping("/definitions/{id}")
    public Result<ProcessDefinitionDTO> getDefinitionById(@PathVariable Long id) {
        return Result.success(processService.getDefinitionById(id));
    }

    @Operation(summary = "创建流程定义")
    @PostMapping("/definitions")
    public Result<ProcessDefinitionDTO> createDefinition(@Valid @RequestBody ProcessDefinitionDTO dto) {
        return Result.success(processService.createDefinition(dto));
    }

    @Operation(summary = "更新流程定义")
    @PutMapping("/definitions/{id}")
    public Result<ProcessDefinitionDTO> updateDefinition(@PathVariable Long id, @RequestBody ProcessDefinitionDTO dto) {
        return Result.success(processService.updateDefinition(id, dto));
    }

    @Operation(summary = "删除流程定义")
    @DeleteMapping("/definitions/{id}")
    public Result<Void> deleteDefinition(@PathVariable Long id) {
        processService.deleteDefinition(id);
        return Result.success();
    }

    @Operation(summary = "启动流程实例")
    @PostMapping("/instances/start")
    public Result<ProcessInstanceDTO> startInstance(@RequestBody Map<String, Object> body) {
        Long definitionId = Long.valueOf(body.get("definitionId").toString());
        String businessKey = (String) body.getOrDefault("businessKey", null);
        Long startUserId = body.get("startUserId") != null ? Long.valueOf(body.get("startUserId").toString()) : null;
        String variables = (String) body.getOrDefault("variables", null);
        return Result.success(processService.startInstance(definitionId, businessKey, startUserId, variables));
    }

    @Operation(summary = "分页查询流程实例列表")
    @GetMapping("/instances")
    public Result<PageResult<ProcessInstanceDTO>> listInstances(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long startUserId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(processService.listInstances(keyword, status, startUserId, page, size));
    }

    @Operation(summary = "根据ID查询流程实例")
    @GetMapping("/instances/{id}")
    public Result<ProcessInstanceDTO> getInstanceById(@PathVariable Long id) {
        return Result.success(processService.getInstanceById(id));
    }

    @Operation(summary = "分页查询任务列表")
    @GetMapping("/tasks")
    public Result<PageResult<ProcessTaskDTO>> listTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(processService.listTasks(keyword, status, assigneeId, page, size));
    }

    @Operation(summary = "根据流程实例ID查询任务")
    @GetMapping("/instances/{instanceId}/tasks")
    public Result<List<ProcessTaskDTO>> getTasksByInstanceId(@PathVariable Long instanceId) {
        return Result.success(processService.getTasksByInstanceId(instanceId));
    }

    @Operation(summary = "完成任务")
    @PostMapping("/tasks/{taskId}/complete")
    public Result<ProcessTaskDTO> completeTask(
            @PathVariable Long taskId,
            @RequestBody Map<String, Object> body) {
        Long userId = body.get("userId") != null ? Long.valueOf(body.get("userId").toString()) : null;
        String comment = (String) body.getOrDefault("comment", null);
        return Result.success(processService.completeTask(taskId, userId, comment));
    }
}

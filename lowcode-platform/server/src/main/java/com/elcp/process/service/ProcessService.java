package com.elcp.process.service;

import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
import com.elcp.process.dto.ProcessDefinitionDTO;
import com.elcp.process.dto.ProcessInstanceDTO;
import com.elcp.process.dto.ProcessTaskDTO;
import com.elcp.process.entity.ProcessDefinition;
import com.elcp.process.entity.ProcessInstance;
import com.elcp.process.entity.ProcessTask;
import com.elcp.process.repository.ProcessDefinitionRepository;
import com.elcp.process.repository.ProcessInstanceRepository;
import com.elcp.process.repository.ProcessTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessService {

    private final ProcessDefinitionRepository processDefinitionRepository;
    private final ProcessInstanceRepository processInstanceRepository;
    private final ProcessTaskRepository processTaskRepository;

    public PageResult<ProcessDefinitionDTO> listDefinitions(String keyword, String status, Long appId, int page, int size) {
        Page<ProcessDefinition> defPage = processDefinitionRepository.search(keyword, status, appId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<ProcessDefinitionDTO> list = defPage.getContent().stream()
                .map(this::toDefinitionDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, defPage.getTotalElements(), page, size);
    }

    public ProcessDefinitionDTO getDefinitionById(Long id) {
        ProcessDefinition def = processDefinitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "流程定义不存在"));
        return toDefinitionDTO(def);
    }

    @Transactional
    public ProcessDefinitionDTO createDefinition(ProcessDefinitionDTO dto) {
        if (processDefinitionRepository.existsByProcessKeyAndDeletedFalse(dto.getProcessKey())) {
            throw new BusinessException(400, "流程Key已存在");
        }

        ProcessDefinition def = ProcessDefinition.builder()
                .processKey(dto.getProcessKey())
                .processName(dto.getProcessName())
                .processType(dto.getProcessType())
                .categoryId(dto.getCategoryId())
                .appId(dto.getAppId())
                .modelId(dto.getModelId())
                .version(dto.getVersion() != null ? dto.getVersion() : "1.0.0")
                .isLatest(true)
                .bpmnXml(dto.getBpmnXml())
                .processJson(dto.getProcessJson())
                .status(dto.getStatus() != null ? dto.getStatus() : "draft")
                .build();

        def = processDefinitionRepository.save(def);
        return toDefinitionDTO(def);
    }

    @Transactional
    public ProcessDefinitionDTO updateDefinition(Long id, ProcessDefinitionDTO dto) {
        ProcessDefinition def = processDefinitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "流程定义不存在"));

        if (dto.getProcessName() != null) def.setProcessName(dto.getProcessName());
        if (dto.getProcessType() != null) def.setProcessType(dto.getProcessType());
        if (dto.getCategoryId() != null) def.setCategoryId(dto.getCategoryId());
        if (dto.getAppId() != null) def.setAppId(dto.getAppId());
        if (dto.getModelId() != null) def.setModelId(dto.getModelId());
        if (dto.getVersion() != null) def.setVersion(dto.getVersion());
        if (dto.getBpmnXml() != null) def.setBpmnXml(dto.getBpmnXml());
        if (dto.getProcessJson() != null) def.setProcessJson(dto.getProcessJson());
        if (dto.getStatus() != null) def.setStatus(dto.getStatus());

        def = processDefinitionRepository.save(def);
        return toDefinitionDTO(def);
    }

    @Transactional
    public void deleteDefinition(Long id) {
        if (!processDefinitionRepository.existsById(id)) {
            throw new BusinessException(404, "流程定义不存在");
        }
        processDefinitionRepository.deleteById(id);
    }

    @Transactional
    public ProcessInstanceDTO startInstance(Long definitionId, String businessKey, Long startUserId, String variables) {
        ProcessDefinition def = processDefinitionRepository.findById(definitionId)
                .orElseThrow(() -> new BusinessException(404, "流程定义不存在"));

        ProcessInstance instance = ProcessInstance.builder()
                .processDefinitionId(definitionId)
                .processKey(def.getProcessKey())
                .processName(def.getProcessName())
                .businessKey(businessKey)
                .startUserId(startUserId)
                .startTime(LocalDateTime.now())
                .status("running")
                .variables(variables)
                .build();

        instance = processInstanceRepository.save(instance);

        ProcessTask startTask = ProcessTask.builder()
                .processInstanceId(instance.getId())
                .processDefinitionId(definitionId)
                .taskKey("start")
                .taskName("提交申请")
                .taskType("userTask")
                .assigneeId(startUserId)
                .status("pending")
                .build();

        processTaskRepository.save(startTask);

        return toInstanceDTO(instance);
    }

    public PageResult<ProcessInstanceDTO> listInstances(String keyword, String status, Long startUserId, int page, int size) {
        Page<ProcessInstance> instancePage = processInstanceRepository.search(keyword, status, startUserId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<ProcessInstanceDTO> list = instancePage.getContent().stream()
                .map(this::toInstanceDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, instancePage.getTotalElements(), page, size);
    }

    public ProcessInstanceDTO getInstanceById(Long id) {
        ProcessInstance instance = processInstanceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "流程实例不存在"));
        return toInstanceDTO(instance);
    }

    @Transactional
    public ProcessTaskDTO completeTask(Long taskId, Long userId, String comment) {
        ProcessTask task = processTaskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(404, "任务不存在"));

        if (!"pending".equals(task.getStatus())) {
            throw new BusinessException(400, "任务已完成或已取消");
        }

        task.setStatus("completed");
        task.setCompleteTime(LocalDateTime.now());
        task.setAssigneeId(userId);
        task.setComment(comment);
        task = processTaskRepository.save(task);

        List<ProcessTask> pendingTasks = processTaskRepository
                .findByProcessInstanceIdAndDeletedFalseOrderByCreateTimeAsc(task.getProcessInstanceId());

        boolean allCompleted = pendingTasks.stream()
                .allMatch(t -> "completed".equals(t.getStatus()) || "cancelled".equals(t.getStatus()));

        if (allCompleted) {
            ProcessInstance instance = processInstanceRepository.findById(task.getProcessInstanceId())
                    .orElseThrow(() -> new BusinessException(404, "流程实例不存在"));
            instance.setStatus("completed");
            instance.setEndTime(LocalDateTime.now());
            processInstanceRepository.save(instance);
        }

        return toTaskDTO(task);
    }

    public PageResult<ProcessTaskDTO> listTasks(String keyword, String status, Long assigneeId, int page, int size) {
        Page<ProcessTask> taskPage = processTaskRepository.search(keyword, status, assigneeId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<ProcessTaskDTO> list = taskPage.getContent().stream()
                .map(this::toTaskDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, taskPage.getTotalElements(), page, size);
    }

    public List<ProcessTaskDTO> getTasksByInstanceId(Long instanceId) {
        return processTaskRepository.findByProcessInstanceIdAndDeletedFalseOrderByCreateTimeAsc(instanceId).stream()
                .map(this::toTaskDTO)
                .collect(Collectors.toList());
    }

    private ProcessDefinitionDTO toDefinitionDTO(ProcessDefinition def) {
        return ProcessDefinitionDTO.builder()
                .id(def.getId())
                .processKey(def.getProcessKey())
                .processName(def.getProcessName())
                .processType(def.getProcessType())
                .categoryId(def.getCategoryId())
                .appId(def.getAppId())
                .modelId(def.getModelId())
                .version(def.getVersion())
                .isLatest(def.getIsLatest())
                .bpmnXml(def.getBpmnXml())
                .processJson(def.getProcessJson())
                .status(def.getStatus())
                .build();
    }

    private ProcessInstanceDTO toInstanceDTO(ProcessInstance instance) {
        return ProcessInstanceDTO.builder()
                .id(instance.getId())
                .processDefinitionId(instance.getProcessDefinitionId())
                .processKey(instance.getProcessKey())
                .processName(instance.getProcessName())
                .businessKey(instance.getBusinessKey())
                .startUserId(instance.getStartUserId())
                .startTime(instance.getStartTime())
                .endTime(instance.getEndTime())
                .status(instance.getStatus())
                .tenantId(instance.getTenantId())
                .variables(instance.getVariables())
                .build();
    }

    private ProcessTaskDTO toTaskDTO(ProcessTask task) {
        return ProcessTaskDTO.builder()
                .id(task.getId())
                .processInstanceId(task.getProcessInstanceId())
                .processDefinitionId(task.getProcessDefinitionId())
                .taskKey(task.getTaskKey())
                .taskName(task.getTaskName())
                .taskType(task.getTaskType())
                .assigneeId(task.getAssigneeId())
                .assigneeName(task.getAssigneeName())
                .claimTime(task.getClaimTime())
                .dueTime(task.getDueTime())
                .completeTime(task.getCompleteTime())
                .status(task.getStatus())
                .variables(task.getVariables())
                .comment(task.getComment())
                .build();
    }
}

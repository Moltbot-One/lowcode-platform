package com.elcp.process.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessTaskDTO {

    private Long id;

    private Long processInstanceId;

    private Long processDefinitionId;

    private String taskKey;

    private String taskName;

    private String taskType;

    private Long assigneeId;

    private String assigneeName;

    private LocalDateTime claimTime;

    private LocalDateTime dueTime;

    private LocalDateTime completeTime;

    private String status;

    private String variables;

    private String comment;
}

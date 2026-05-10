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
public class ProcessInstanceDTO {

    private Long id;

    private Long processDefinitionId;

    private String processKey;

    private String processName;

    private String businessKey;

    private Long startUserId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String status;

    private Long tenantId;

    private String variables;
}

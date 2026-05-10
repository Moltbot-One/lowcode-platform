package com.elcp.process.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessDefinitionDTO {

    private Long id;

    @NotBlank(message = "流程Key不能为空")
    private String processKey;

    @NotBlank(message = "流程名称不能为空")
    private String processName;

    private String processType;

    private Long categoryId;

    private Long appId;

    private Long modelId;

    private String version;

    private Boolean isLatest;

    private String bpmnXml;

    private String processJson;

    private String status;
}

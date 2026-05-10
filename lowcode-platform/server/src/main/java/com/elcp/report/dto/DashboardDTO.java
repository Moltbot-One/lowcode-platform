package com.elcp.report.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {

    private Long id;

    @NotBlank(message = "仪表盘名称不能为空")
    private String dashboardName;

    private String dashboardDesc;

    private Long appId;

    private String layoutConfig;

    private Integer refreshInterval;

    private String status;
}

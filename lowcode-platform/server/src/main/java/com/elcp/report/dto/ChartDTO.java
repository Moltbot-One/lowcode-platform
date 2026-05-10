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
public class ChartDTO {

    private Long id;

    @NotBlank(message = "图表名称不能为空")
    private String chartName;

    @NotBlank(message = "图表类型不能为空")
    private String chartType;

    private Long dashboardId;

    private String dataSourceConfig;

    private String dimensionConfig;

    private String measureConfig;

    private String filterConfig;

    private String styleConfig;
}

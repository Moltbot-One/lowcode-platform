package com.elcp.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageDTO {

    private Long id;

    @NotBlank(message = "页面编码不能为空")
    private String pageCode;

    @NotBlank(message = "页面名称不能为空")
    private String pageName;

    private String pageType;

    @NotNull(message = "应用ID不能为空")
    private Long appId;

    private Long parentId;

    private String componentConfig;

    private String dataConfig;

    private String eventConfig;

    private String styleConfig;

    private Integer sortOrder;

    private Boolean isHome;

    private String status;
}

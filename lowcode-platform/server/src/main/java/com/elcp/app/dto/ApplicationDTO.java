package com.elcp.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDTO {

    private Long id;

    @NotBlank(message = "应用编码不能为空")
    private String appCode;

    @NotBlank(message = "应用名称不能为空")
    private String appName;

    private String appType;

    private String appIcon;

    private String appDesc;

    private Long tenantId;

    private String status;

    private String version;

    private Long homePageId;

    private String themeConfig;

    private String menuConfig;

    private LocalDateTime publishTime;
}

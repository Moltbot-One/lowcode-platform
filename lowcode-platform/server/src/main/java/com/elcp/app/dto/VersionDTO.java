package com.elcp.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionDTO {

    private Long id;

    private Long appId;

    private String version;

    private String versionDesc;

    private String pageConfig;

    private String dataConfig;

    private String flowConfig;

    private String status;

    private LocalDateTime publishTime;
}

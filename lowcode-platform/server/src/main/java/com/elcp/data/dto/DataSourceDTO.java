package com.elcp.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataSourceDTO {

    private Long id;

    private String sourceName;

    private String sourceType;

    private String host;

    private Integer port;

    private String databaseName;

    private String username;

    private String password;

    private String jdbcUrl;

    private String driverClass;

    private String poolConfig;

    private Long tenantId;

    private String status;
}

package com.elcp.data.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "data_source")
@SQLDelete(sql = "UPDATE data_source SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataSource extends BaseEntity {

    @Column(name = "source_name", nullable = false, length = 128)
    private String sourceName;

    @Column(name = "source_type", nullable = false, length = 20)
    private String sourceType;

    @Column(name = "host", length = 256)
    private String host;

    @Column(name = "port")
    private Integer port;

    @Column(name = "database_name", length = 128)
    private String databaseName;

    @Column(name = "username", length = 64)
    private String username;

    @Column(name = "password", length = 256)
    private String password;

    @Column(name = "jdbc_url", length = 512)
    private String jdbcUrl;

    @Column(name = "driver_class", length = 256)
    private String driverClass;

    @Column(name = "pool_config", columnDefinition = "TEXT")
    private String poolConfig;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "status", length = 20)
    private String status;
}

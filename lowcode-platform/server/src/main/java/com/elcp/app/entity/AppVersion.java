package com.elcp.app.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;

@Entity
@Table(name = "app_version")
@SQLDelete(sql = "UPDATE app_version SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppVersion extends BaseEntity {

    @Column(name = "app_id", nullable = false)
    private Long appId;

    @Column(name = "version", nullable = false, length = 20)
    private String version;

    @Column(name = "version_desc", length = 512)
    private String versionDesc;

    @Column(name = "page_config", columnDefinition = "TEXT")
    private String pageConfig;

    @Column(name = "data_config", columnDefinition = "TEXT")
    private String dataConfig;

    @Column(name = "flow_config", columnDefinition = "TEXT")
    private String flowConfig;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "publish_time")
    private LocalDateTime publishTime;
}

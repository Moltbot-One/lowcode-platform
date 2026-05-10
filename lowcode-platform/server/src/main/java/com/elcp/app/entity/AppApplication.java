package com.elcp.app.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;

@Entity
@Table(name = "app_application")
@SQLDelete(sql = "UPDATE app_application SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppApplication extends BaseEntity {

    @Column(name = "app_code", nullable = false, unique = true, length = 64)
    private String appCode;

    @Column(name = "app_name", nullable = false, length = 128)
    private String appName;

    @Column(name = "app_type", length = 20)
    private String appType;

    @Column(name = "app_icon", length = 128)
    private String appIcon;

    @Column(name = "app_desc", length = 512)
    private String appDesc;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "version", length = 20)
    private String version;

    @Column(name = "home_page_id")
    private Long homePageId;

    @Column(name = "theme_config", columnDefinition = "TEXT")
    private String themeConfig;

    @Column(name = "menu_config", columnDefinition = "TEXT")
    private String menuConfig;

    @Column(name = "publish_time")
    private LocalDateTime publishTime;
}

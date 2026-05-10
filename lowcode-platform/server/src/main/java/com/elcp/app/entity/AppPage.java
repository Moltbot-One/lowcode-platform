package com.elcp.app.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "app_page")
@SQLDelete(sql = "UPDATE app_page SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppPage extends BaseEntity {

    @Column(name = "page_code", nullable = false, length = 64)
    private String pageCode;

    @Column(name = "page_name", nullable = false, length = 128)
    private String pageName;

    @Column(name = "page_type", length = 20)
    private String pageType;

    @Column(name = "app_id", nullable = false)
    private Long appId;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "component_config", columnDefinition = "TEXT")
    private String componentConfig;

    @Column(name = "data_config", columnDefinition = "TEXT")
    private String dataConfig;

    @Column(name = "event_config", columnDefinition = "TEXT")
    private String eventConfig;

    @Column(name = "style_config", columnDefinition = "TEXT")
    private String styleConfig;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "is_home")
    private Boolean isHome = false;

    @Column(name = "status", length = 20)
    private String status;
}

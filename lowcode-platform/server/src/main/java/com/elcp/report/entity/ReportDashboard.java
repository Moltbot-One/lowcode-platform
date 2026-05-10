package com.elcp.report.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "report_dashboard")
@SQLDelete(sql = "UPDATE report_dashboard SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDashboard extends BaseEntity {

    @Column(name = "dashboard_name", nullable = false, length = 128)
    private String dashboardName;

    @Column(name = "dashboard_desc", length = 512)
    private String dashboardDesc;

    @Column(name = "app_id")
    private Long appId;

    @Column(name = "layout_config", columnDefinition = "TEXT")
    private String layoutConfig;

    @Column(name = "refresh_interval")
    private Integer refreshInterval;

    @Column(name = "status", length = 20)
    private String status;
}

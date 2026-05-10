package com.elcp.report.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "report_chart")
@SQLDelete(sql = "UPDATE report_chart SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportChart extends BaseEntity {

    @Column(name = "chart_name", nullable = false, length = 128)
    private String chartName;

    @Column(name = "chart_type", nullable = false, length = 20)
    private String chartType;

    @Column(name = "dashboard_id")
    private Long dashboardId;

    @Column(name = "data_source_config", columnDefinition = "TEXT")
    private String dataSourceConfig;

    @Column(name = "dimension_config", columnDefinition = "TEXT")
    private String dimensionConfig;

    @Column(name = "measure_config", columnDefinition = "TEXT")
    private String measureConfig;

    @Column(name = "filter_config", columnDefinition = "TEXT")
    private String filterConfig;

    @Column(name = "style_config", columnDefinition = "TEXT")
    private String styleConfig;
}

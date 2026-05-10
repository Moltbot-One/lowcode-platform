package com.elcp.process.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "process_definition")
@SQLDelete(sql = "UPDATE process_definition SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessDefinition extends BaseEntity {

    @Column(name = "process_key", nullable = false, unique = true, length = 64)
    private String processKey;

    @Column(name = "process_name", nullable = false, length = 128)
    private String processName;

    @Column(name = "process_type", length = 20)
    private String processType;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "app_id")
    private Long appId;

    @Column(name = "model_id")
    private Long modelId;

    @Column(name = "version", length = 20)
    private String version;

    @Column(name = "is_latest")
    private Boolean isLatest = true;

    @Column(name = "bpmn_xml", columnDefinition = "TEXT")
    private String bpmnXml;

    @Column(name = "process_json", columnDefinition = "TEXT")
    private String processJson;

    @Column(name = "status", length = 20)
    private String status;
}

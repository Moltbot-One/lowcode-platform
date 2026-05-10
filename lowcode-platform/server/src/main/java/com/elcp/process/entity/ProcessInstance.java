package com.elcp.process.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;

@Entity
@Table(name = "process_instance")
@SQLDelete(sql = "UPDATE process_instance SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessInstance extends BaseEntity {

    @Column(name = "process_definition_id", nullable = false)
    private Long processDefinitionId;

    @Column(name = "process_key", length = 64)
    private String processKey;

    @Column(name = "process_name", length = 128)
    private String processName;

    @Column(name = "business_key", length = 128)
    private String businessKey;

    @Column(name = "start_user_id")
    private Long startUserId;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "variables", columnDefinition = "TEXT")
    private String variables;
}

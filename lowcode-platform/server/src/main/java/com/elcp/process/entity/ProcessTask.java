package com.elcp.process.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;

@Entity
@Table(name = "process_task")
@SQLDelete(sql = "UPDATE process_task SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessTask extends BaseEntity {

    @Column(name = "process_instance_id", nullable = false)
    private Long processInstanceId;

    @Column(name = "process_definition_id")
    private Long processDefinitionId;

    @Column(name = "task_key", length = 64)
    private String taskKey;

    @Column(name = "task_name", nullable = false, length = 128)
    private String taskName;

    @Column(name = "task_type", length = 20)
    private String taskType;

    @Column(name = "assignee_id")
    private Long assigneeId;

    @Column(name = "assignee_name", length = 64)
    private String assigneeName;

    @Column(name = "claim_time")
    private LocalDateTime claimTime;

    @Column(name = "due_time")
    private LocalDateTime dueTime;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "variables", columnDefinition = "TEXT")
    private String variables;

    @Column(name = "comment", length = 512)
    private String comment;
}

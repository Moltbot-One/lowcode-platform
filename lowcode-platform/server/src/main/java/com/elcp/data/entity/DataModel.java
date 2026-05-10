package com.elcp.data.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;

@Entity
@Table(name = "data_model")
@SQLDelete(sql = "UPDATE data_model SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataModel extends BaseEntity {

    @Column(name = "model_code", nullable = false, unique = true, length = 64)
    private String modelCode;

    @Column(name = "model_name", nullable = false, length = 128)
    private String modelName;

    @Column(name = "model_type", length = 20)
    private String modelType;

    @Column(name = "table_name", nullable = false, length = 128)
    private String tableName;

    @Column(name = "source_id")
    private Long sourceId;

    @Column(name = "app_id")
    private Long appId;

    @Column(name = "is_tree")
    private Boolean isTree = false;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "publish_time")
    private LocalDateTime publishTime;
}

package com.elcp.data.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "data_field")
@SQLDelete(sql = "UPDATE data_field SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataField extends BaseEntity {

    @Column(name = "model_id", nullable = false)
    private Long modelId;

    @Column(name = "field_code", nullable = false, length = 64)
    private String fieldCode;

    @Column(name = "field_name", nullable = false, length = 128)
    private String fieldName;

    @Column(name = "column_name", nullable = false, length = 128)
    private String columnName;

    @Column(name = "data_type", nullable = false, length = 20)
    private String dataType;

    @Column(name = "length")
    private Integer length;

    @Column(name = "is_pk")
    private Boolean isPk = false;

    @Column(name = "is_required")
    private Boolean isRequired = false;

    @Column(name = "is_unique")
    private Boolean isUnique = false;

    @Column(name = "is_index")
    private Boolean isIndex = false;

    @Column(name = "default_value", length = 256)
    private String defaultValue;

    @Column(name = "field_type", length = 20)
    private String fieldType;

    @Column(name = "field_props", columnDefinition = "TEXT")
    private String fieldProps;

    @Column(name = "field_rules", columnDefinition = "TEXT")
    private String fieldRules;

    @Column(name = "sort_order")
    private Integer sortOrder;
}

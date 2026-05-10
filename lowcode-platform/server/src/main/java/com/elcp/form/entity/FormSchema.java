package com.elcp.form.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "form_schema")
@SQLDelete(sql = "UPDATE form_schema SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormSchema extends BaseEntity {

    @Column(name = "form_code", nullable = false, unique = true, length = 64)
    private String formCode;

    @Column(name = "form_name", nullable = false, length = 128)
    private String formName;

    @Column(name = "form_type", length = 20)
    private String formType;

    @Column(name = "app_id")
    private Long appId;

    @Column(name = "page_id")
    private Long pageId;

    @Column(name = "schema_json", columnDefinition = "TEXT")
    private String schemaJson;

    @Column(name = "version", length = 20)
    private String version;

    @Column(name = "status", length = 20)
    private String status;
}

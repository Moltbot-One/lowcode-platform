package com.elcp.system.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "sys_role")
@SQLDelete(sql = "UPDATE sys_role SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysRole extends BaseEntity {

    @Column(name = "role_code", nullable = false, unique = true, length = 64)
    private String roleCode;

    @Column(name = "role_name", nullable = false, length = 128)
    private String roleName;

    @Column(name = "role_desc", length = 256)
    private String roleDesc;

    @Column(name = "role_type", length = 20)
    private String roleType;

    @Column(name = "data_scope", length = 20)
    private String dataScope;

    @Column(name = "status")
    private Boolean status = true;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "tenant_id")
    private Long tenantId;
}

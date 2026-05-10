package com.elcp.system.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;

@Entity
@Table(name = "sys_tenant")
@SQLDelete(sql = "UPDATE sys_tenant SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysTenant extends BaseEntity {

    @Column(name = "tenant_code", nullable = false, unique = true, length = 64)
    private String tenantCode;

    @Column(name = "tenant_name", nullable = false, length = 128)
    private String tenantName;

    @Column(name = "tenant_type", length = 20)
    private String tenantType;

    @Column(name = "status")
    private Boolean status = true;

    @Column(name = "expire_time")
    private LocalDateTime expireTime;

    @Column(name = "max_apps")
    private Integer maxApps;

    @Column(name = "max_users")
    private Integer maxUsers;

    @Column(name = "contact_name", length = 64)
    private String contactName;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;
}

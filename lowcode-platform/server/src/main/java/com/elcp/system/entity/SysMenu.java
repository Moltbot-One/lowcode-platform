package com.elcp.system.entity;

import com.elcp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "sys_menu")
@SQLDelete(sql = "UPDATE sys_menu SET deleted = true WHERE id = ?")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysMenu extends BaseEntity {

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "menu_type", nullable = false, length = 20)
    private String menuType;

    @Column(name = "menu_name", nullable = false, length = 128)
    private String menuName;

    @Column(name = "menu_code", length = 64)
    private String menuCode;

    @Column(name = "icon", length = 128)
    private String icon;

    @Column(name = "path", length = 256)
    private String path;

    @Column(name = "component", length = 256)
    private String component;

    @Column(name = "permission", length = 128)
    private String permission;

    @Column(name = "is_external")
    private Boolean isExternal = false;

    @Column(name = "is_cache")
    private Boolean isCache = false;

    @Column(name = "is_hidden")
    private Boolean isHidden = false;

    @Column(name = "status")
    private Boolean status = true;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "tenant_id")
    private Long tenantId;
}

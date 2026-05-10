package com.elcp.system.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sys_role_menu")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysRoleMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Column(name = "menu_id", nullable = false)
    private Long menuId;
}

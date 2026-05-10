package com.elcp.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuDTO {

    private Long id;

    private Long parentId;

    @NotNull(message = "菜单类型不能为空")
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;

    @NotBlank(message = "菜单名称不能为空")
    private String menuName;

    private String menuCode;

    private String icon;

    private String path;

    private String component;

    private String permission;

    private Boolean isExternal;

    private Boolean isCache;

    private Boolean isHidden;

    private Boolean status;

    private Integer sortOrder;

    private Long tenantId;

    private List<MenuDTO> children;
}

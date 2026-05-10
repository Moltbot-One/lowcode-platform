package com.elcp.system.service;

import com.elcp.system.dto.MenuDTO;
import com.elcp.system.entity.SysMenu;
import com.elcp.system.repository.SysMenuRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MenuService {

    private final SysMenuRepository sysMenuRepository;

    public List<MenuDTO> getMenuTree(Long tenantId) {
        List<SysMenu> menus = tenantId != null
                ? sysMenuRepository.findAllByTenantId(tenantId)
                : sysMenuRepository.findByDeletedFalseAndStatusTrueOrderBySortOrderAsc();
        return buildTree(menus);
    }

    public List<MenuDTO> getMenuTreeByRoleIds(List<Long> roleIds) {
        List<SysMenu> menus = sysMenuRepository.findByRoleIds(roleIds);
        return buildTree(menus);
    }

    private List<MenuDTO> buildTree(List<SysMenu> menus) {
        List<MenuDTO> dtoList = menus.stream().map(this::toDTO).collect(Collectors.toList());

        List<MenuDTO> roots = new ArrayList<>();
        for (MenuDTO dto : dtoList) {
            if (dto.getParentId() == null || dto.getParentId() == 0) {
                roots.add(dto);
            } else {
                dtoList.stream()
                        .filter(parent -> parent.getId().equals(dto.getParentId()))
                        .findFirst()
                        .ifPresent(parent -> {
                            if (parent.getChildren() == null) {
                                parent.setChildren(new ArrayList<>());
                            }
                            parent.getChildren().add(dto);
                        });
            }
        }
        return roots;
    }

    private MenuDTO toDTO(SysMenu menu) {
        return MenuDTO.builder()
                .id(menu.getId())
                .parentId(menu.getParentId())
                .menuType(menu.getMenuType())
                .menuName(menu.getMenuName())
                .menuCode(menu.getMenuCode())
                .icon(menu.getIcon())
                .path(menu.getPath())
                .component(menu.getComponent())
                .permission(menu.getPermission())
                .isExternal(menu.getIsExternal())
                .isCache(menu.getIsCache())
                .isHidden(menu.getIsHidden())
                .status(menu.getStatus())
                .sortOrder(menu.getSortOrder())
                .tenantId(menu.getTenantId())
                .build();
    }
}

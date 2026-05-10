package com.elcp.system.service;

import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
import com.elcp.system.dto.RoleDTO;
import com.elcp.system.entity.SysRole;
import com.elcp.system.entity.SysRoleMenu;
import com.elcp.system.repository.SysRoleMenuRepository;
import com.elcp.system.repository.SysRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final SysRoleRepository sysRoleRepository;
    private final SysRoleMenuRepository sysRoleMenuRepository;

    public PageResult<RoleDTO> list(String keyword, Boolean status, Long tenantId, int page, int size) {
        Page<SysRole> rolePage = sysRoleRepository.search(keyword, status, tenantId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.ASC, "sortOrder")));

        List<RoleDTO> list = rolePage.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, rolePage.getTotalElements(), page, size);
    }

    public RoleDTO getById(Long id) {
        SysRole role = sysRoleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "角色不存在"));
        return toDTO(role);
    }

    @Transactional
    public RoleDTO create(RoleDTO dto) {
        if (sysRoleRepository.existsByRoleCodeAndDeletedFalse(dto.getRoleCode())) {
            throw new BusinessException(400, "角色编码已存在");
        }

        SysRole role = SysRole.builder()
                .roleCode(dto.getRoleCode())
                .roleName(dto.getRoleName())
                .roleDesc(dto.getRoleDesc())
                .roleType(dto.getRoleType())
                .dataScope(dto.getDataScope())
                .status(dto.getStatus() != null ? dto.getStatus() : true)
                .sortOrder(dto.getSortOrder())
                .tenantId(dto.getTenantId())
                .build();

        role = sysRoleRepository.save(role);

        if (dto.getMenuIds() != null && !dto.getMenuIds().isEmpty()) {
            Long roleId = role.getId();
            List<SysRoleMenu> roleMenus = dto.getMenuIds().stream()
                    .map(menuId -> SysRoleMenu.builder().roleId(roleId).menuId(menuId).build())
                    .collect(Collectors.toList());
            sysRoleMenuRepository.saveAll(roleMenus);
        }

        return toDTO(role);
    }

    @Transactional
    public RoleDTO update(Long id, RoleDTO dto) {
        SysRole role = sysRoleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "角色不存在"));

        if (dto.getRoleName() != null) role.setRoleName(dto.getRoleName());
        if (dto.getRoleDesc() != null) role.setRoleDesc(dto.getRoleDesc());
        if (dto.getRoleType() != null) role.setRoleType(dto.getRoleType());
        if (dto.getDataScope() != null) role.setDataScope(dto.getDataScope());
        if (dto.getStatus() != null) role.setStatus(dto.getStatus());
        if (dto.getSortOrder() != null) role.setSortOrder(dto.getSortOrder());
        if (dto.getTenantId() != null) role.setTenantId(dto.getTenantId());

        role = sysRoleRepository.save(role);

        if (dto.getMenuIds() != null) {
            sysRoleMenuRepository.deleteByRoleId(id);
            if (!dto.getMenuIds().isEmpty()) {
                List<SysRoleMenu> roleMenus = dto.getMenuIds().stream()
                        .map(menuId -> SysRoleMenu.builder().roleId(id).menuId(menuId).build())
                        .collect(Collectors.toList());
                sysRoleMenuRepository.saveAll(roleMenus);
            }
        }

        return toDTO(role);
    }

    @Transactional
    public void delete(Long id) {
        if (!sysRoleRepository.existsById(id)) {
            throw new BusinessException(404, "角色不存在");
        }
        sysRoleRepository.deleteById(id);
        sysRoleMenuRepository.deleteByRoleId(id);
    }

    private RoleDTO toDTO(SysRole role) {
        List<Long> menuIds = sysRoleMenuRepository.findByRoleId(role.getId()).stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList());

        return RoleDTO.builder()
                .id(role.getId())
                .roleCode(role.getRoleCode())
                .roleName(role.getRoleName())
                .roleDesc(role.getRoleDesc())
                .roleType(role.getRoleType())
                .dataScope(role.getDataScope())
                .status(role.getStatus())
                .sortOrder(role.getSortOrder())
                .tenantId(role.getTenantId())
                .menuIds(menuIds)
                .build();
    }
}

package com.elcp.system.service;

import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
import com.elcp.system.dto.MenuDTO;
import com.elcp.system.dto.UserDTO;
import com.elcp.system.entity.SysMenu;
import com.elcp.system.entity.SysRoleMenu;
import com.elcp.system.entity.SysUser;
import com.elcp.system.entity.SysUserRole;
import com.elcp.system.repository.SysMenuRepository;
import com.elcp.system.repository.SysRoleMenuRepository;
import com.elcp.system.repository.SysUserRepository;
import com.elcp.system.repository.SysUserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserRepository sysUserRepository;
    private final SysUserRoleRepository sysUserRoleRepository;
    private final SysRoleMenuRepository sysRoleMenuRepository;
    private final SysMenuRepository sysMenuRepository;
    private final MenuService menuService;
    private final PasswordEncoder passwordEncoder;

    public PageResult<UserDTO> list(String keyword, Boolean status, Long tenantId, int page, int size) {
        Page<SysUser> userPage = sysUserRepository.search(keyword, status, tenantId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<UserDTO> list = userPage.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, userPage.getTotalElements(), page, size);
    }

    public UserDTO getById(Long id) {
        SysUser user = sysUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        return toDTO(user);
    }

    @Transactional
    public UserDTO create(UserDTO dto) {
        if (sysUserRepository.existsByUsernameAndDeletedFalse(dto.getUsername())) {
            throw new BusinessException(400, "用户名已存在");
        }

        SysUser user = SysUser.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .nickname(dto.getNickname())
                .realName(dto.getRealName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .avatar(dto.getAvatar())
                .gender(dto.getGender())
                .status(dto.getStatus() != null ? dto.getStatus() : true)
                .userType(dto.getUserType())
                .deptId(dto.getDeptId())
                .tenantId(dto.getTenantId())
                .build();

        user = sysUserRepository.save(user);

        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            Long userId = user.getId();
            List<SysUserRole> userRoles = dto.getRoleIds().stream()
                    .map(roleId -> SysUserRole.builder().userId(userId).roleId(roleId).build())
                    .collect(Collectors.toList());
            sysUserRoleRepository.saveAll(userRoles);
        }

        return toDTO(user);
    }

    @Transactional
    public UserDTO update(Long id, UserDTO dto) {
        SysUser user = sysUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));

        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getRealName() != null) user.setRealName(dto.getRealName());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getAvatar() != null) user.setAvatar(dto.getAvatar());
        if (dto.getGender() != null) user.setGender(dto.getGender());
        if (dto.getStatus() != null) user.setStatus(dto.getStatus());
        if (dto.getUserType() != null) user.setUserType(dto.getUserType());
        if (dto.getDeptId() != null) user.setDeptId(dto.getDeptId());
        if (dto.getTenantId() != null) user.setTenantId(dto.getTenantId());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        user = sysUserRepository.save(user);

        if (dto.getRoleIds() != null) {
            sysUserRoleRepository.deleteByUserId(id);
            if (!dto.getRoleIds().isEmpty()) {
                List<SysUserRole> userRoles = dto.getRoleIds().stream()
                        .map(roleId -> SysUserRole.builder().userId(id).roleId(roleId).build())
                        .collect(Collectors.toList());
                sysUserRoleRepository.saveAll(userRoles);
            }
        }

        return toDTO(user);
    }

    @Transactional
    public void delete(Long id) {
        if (!sysUserRepository.existsById(id)) {
            throw new BusinessException(404, "用户不存在");
        }
        sysUserRepository.deleteById(id);
        sysUserRoleRepository.deleteByUserId(id);
    }

    private UserDTO toDTO(SysUser user) {
        List<Long> roleIds = sysUserRoleRepository.findByUserId(user.getId()).stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());

        List<String> permissions = new ArrayList<>();
        List<SysMenu> menuList = new ArrayList<>();
        if (!roleIds.isEmpty()) {
            List<Long> menuIds = sysRoleMenuRepository.findByRoleIdIn(roleIds).stream()
                    .map(SysRoleMenu::getMenuId)
                    .distinct()
                    .collect(Collectors.toList());
            menuList = sysMenuRepository.findAllById(menuIds);
            permissions = menuList.stream()
                    .map(SysMenu::getPermission)
                    .filter(p -> p != null && !p.isBlank())
                    .collect(Collectors.toList());
        }

        List<MenuDTO> menuTree = roleIds.isEmpty()
                ? List.of()
                : menuService.getMenuTreeByRoleIds(roleIds);

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .realName(user.getRealName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .gender(user.getGender())
                .status(user.getStatus())
                .userType(user.getUserType())
                .deptId(user.getDeptId())
                .tenantId(user.getTenantId())
                .roleIds(roleIds)
                .permissions(permissions)
                .menus(menuTree)
                .build();
    }
}

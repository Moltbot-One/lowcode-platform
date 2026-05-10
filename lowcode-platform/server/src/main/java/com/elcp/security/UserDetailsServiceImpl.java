package com.elcp.security;

import com.elcp.system.entity.SysRole;
import com.elcp.system.entity.SysUser;
import com.elcp.system.entity.SysUserRole;
import com.elcp.system.repository.SysRoleRepository;
import com.elcp.system.repository.SysUserRepository;
import com.elcp.system.repository.SysUserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserRepository sysUserRepository;
    private final SysUserRoleRepository sysUserRoleRepository;
    private final SysRoleRepository sysRoleRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        if (!Boolean.TRUE.equals(user.getStatus())) {
            throw new UsernameNotFoundException("用户已被禁用: " + username);
        }

        List<SysUserRole> userRoles = sysUserRoleRepository.findByUserId(user.getId());
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        List<SysRole> roles = sysRoleRepository.findAllById(roleIds);

        List<SimpleGrantedAuthority> authorities = roles.stream()
                .filter(r -> Boolean.TRUE.equals(r.getStatus()))
                .map(role -> new SimpleGrantedAuthority(role.getRoleCode()))
                .collect(Collectors.toList());

        return User.builder()
                .username(String.valueOf(user.getId()))
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(!Boolean.TRUE.equals(user.getStatus()))
                .credentialsExpired(false)
                .disabled(!Boolean.TRUE.equals(user.getStatus()))
                .build();
    }
}

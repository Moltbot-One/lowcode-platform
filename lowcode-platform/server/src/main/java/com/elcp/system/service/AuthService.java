package com.elcp.system.service;

import com.elcp.common.BusinessException;
import com.elcp.security.JwtTokenProvider;
import com.elcp.system.dto.LoginRequest;
import com.elcp.system.dto.LoginResponse;
import com.elcp.system.entity.SysRole;
import com.elcp.system.entity.SysUser;
import com.elcp.system.entity.SysUserRole;
import com.elcp.system.repository.SysRoleRepository;
import com.elcp.system.repository.SysUserRepository;
import com.elcp.system.repository.SysUserRoleRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserRepository sysUserRepository;
    private final SysUserRoleRepository sysUserRoleRepository;
    private final SysRoleRepository sysRoleRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        SysUser user = sysUserRepository.findByUsernameAndDeletedFalse(request.getUsername())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (!Boolean.TRUE.equals(user.getStatus())) {
            throw new BusinessException(401, "用户已被禁用");
        }

        List<SysUserRole> userRoles = sysUserRoleRepository.findByUserId(user.getId());
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        List<SysRole> roles = sysRoleRepository.findAllById(roleIds);
        List<String> roleCodes = roles.stream()
                .filter(r -> Boolean.TRUE.equals(r.getStatus()))
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());

        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(),
                user.getTenantId(), roleCodes);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername());

        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(getClientIp(httpRequest));
        sysUserRepository.save(user);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(86400L)
                .tokenType("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .tenantId(user.getTenantId())
                .roles(roleCodes)
                .build();
    }

    @Transactional
    public void logout(Long userId) {
        log.info("User {} logged out", userId);
    }

    @Transactional
    public LoginResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException(401, "刷新令牌无效或已过期");
        }

        if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new BusinessException(401, "不是有效的刷新令牌");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);

        SysUser user = sysUserRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(401, "用户不存在"));

        List<SysUserRole> userRoles = sysUserRoleRepository.findByUserId(user.getId());
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        List<SysRole> roles = sysRoleRepository.findAllById(roleIds);
        List<String> roleCodes = roles.stream()
                .filter(r -> Boolean.TRUE.equals(r.getStatus()))
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());

        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(),
                user.getTenantId(), roleCodes);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername());

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(86400L)
                .tokenType("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .tenantId(user.getTenantId())
                .roles(roleCodes)
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}

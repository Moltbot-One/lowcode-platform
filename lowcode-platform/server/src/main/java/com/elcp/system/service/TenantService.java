package com.elcp.system.service;

import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
import com.elcp.system.dto.TenantDTO;
import com.elcp.system.entity.SysTenant;
import com.elcp.system.repository.SysTenantRepository;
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
public class TenantService {

    private final SysTenantRepository sysTenantRepository;

    public PageResult<TenantDTO> list(String keyword, Boolean status, int page, int size) {
        Page<SysTenant> tenantPage = sysTenantRepository.search(keyword, status,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<TenantDTO> list = tenantPage.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, tenantPage.getTotalElements(), page, size);
    }

    public TenantDTO getById(Long id) {
        SysTenant tenant = sysTenantRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "租户不存在"));
        return toDTO(tenant);
    }

    @Transactional
    public TenantDTO create(TenantDTO dto) {
        if (sysTenantRepository.existsByTenantCodeAndDeletedFalse(dto.getTenantCode())) {
            throw new BusinessException(400, "租户编码已存在");
        }

        SysTenant tenant = SysTenant.builder()
                .tenantCode(dto.getTenantCode())
                .tenantName(dto.getTenantName())
                .tenantType(dto.getTenantType())
                .status(dto.getStatus() != null ? dto.getStatus() : true)
                .expireTime(dto.getExpireTime())
                .maxApps(dto.getMaxApps())
                .maxUsers(dto.getMaxUsers())
                .contactName(dto.getContactName())
                .contactPhone(dto.getContactPhone())
                .build();

        tenant = sysTenantRepository.save(tenant);
        return toDTO(tenant);
    }

    @Transactional
    public TenantDTO update(Long id, TenantDTO dto) {
        SysTenant tenant = sysTenantRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "租户不存在"));

        if (dto.getTenantName() != null) tenant.setTenantName(dto.getTenantName());
        if (dto.getTenantType() != null) tenant.setTenantType(dto.getTenantType());
        if (dto.getStatus() != null) tenant.setStatus(dto.getStatus());
        if (dto.getExpireTime() != null) tenant.setExpireTime(dto.getExpireTime());
        if (dto.getMaxApps() != null) tenant.setMaxApps(dto.getMaxApps());
        if (dto.getMaxUsers() != null) tenant.setMaxUsers(dto.getMaxUsers());
        if (dto.getContactName() != null) tenant.setContactName(dto.getContactName());
        if (dto.getContactPhone() != null) tenant.setContactPhone(dto.getContactPhone());

        tenant = sysTenantRepository.save(tenant);
        return toDTO(tenant);
    }

    @Transactional
    public void delete(Long id) {
        if (!sysTenantRepository.existsById(id)) {
            throw new BusinessException(404, "租户不存在");
        }
        sysTenantRepository.deleteById(id);
    }

    private TenantDTO toDTO(SysTenant tenant) {
        return TenantDTO.builder()
                .id(tenant.getId())
                .tenantCode(tenant.getTenantCode())
                .tenantName(tenant.getTenantName())
                .tenantType(tenant.getTenantType())
                .status(tenant.getStatus())
                .expireTime(tenant.getExpireTime())
                .maxApps(tenant.getMaxApps())
                .maxUsers(tenant.getMaxUsers())
                .contactName(tenant.getContactName())
                .contactPhone(tenant.getContactPhone())
                .build();
    }
}

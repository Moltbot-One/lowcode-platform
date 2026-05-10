package com.elcp.app.service;

import com.elcp.app.dto.ApplicationDTO;
import com.elcp.app.dto.VersionDTO;
import com.elcp.app.entity.AppApplication;
import com.elcp.app.entity.AppVersion;
import com.elcp.app.repository.AppApplicationRepository;
import com.elcp.app.repository.AppVersionRepository;
import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final AppApplicationRepository appApplicationRepository;
    private final AppVersionRepository appVersionRepository;

    public PageResult<ApplicationDTO> list(String keyword, String status, Long tenantId, int page, int size) {
        Page<AppApplication> appPage = appApplicationRepository.search(keyword, status, tenantId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<ApplicationDTO> list = appPage.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, appPage.getTotalElements(), page, size);
    }

    public ApplicationDTO getById(Long id) {
        AppApplication app = appApplicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "应用不存在"));
        return toDTO(app);
    }

    @Transactional
    public ApplicationDTO create(ApplicationDTO dto) {
        if (appApplicationRepository.existsByAppCodeAndDeletedFalse(dto.getAppCode())) {
            throw new BusinessException(400, "应用编码已存在");
        }

        AppApplication app = AppApplication.builder()
                .appCode(dto.getAppCode())
                .appName(dto.getAppName())
                .appType(dto.getAppType())
                .appIcon(dto.getAppIcon())
                .appDesc(dto.getAppDesc())
                .tenantId(dto.getTenantId())
                .status(dto.getStatus() != null ? dto.getStatus() : "draft")
                .version(dto.getVersion() != null ? dto.getVersion() : "1.0.0")
                .homePageId(dto.getHomePageId())
                .themeConfig(dto.getThemeConfig())
                .menuConfig(dto.getMenuConfig())
                .build();

        app = appApplicationRepository.save(app);
        return toDTO(app);
    }

    @Transactional
    public ApplicationDTO update(Long id, ApplicationDTO dto) {
        AppApplication app = appApplicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "应用不存在"));

        if (dto.getAppName() != null) app.setAppName(dto.getAppName());
        if (dto.getAppType() != null) app.setAppType(dto.getAppType());
        if (dto.getAppIcon() != null) app.setAppIcon(dto.getAppIcon());
        if (dto.getAppDesc() != null) app.setAppDesc(dto.getAppDesc());
        if (dto.getStatus() != null) app.setStatus(dto.getStatus());
        if (dto.getVersion() != null) app.setVersion(dto.getVersion());
        if (dto.getHomePageId() != null) app.setHomePageId(dto.getHomePageId());
        if (dto.getThemeConfig() != null) app.setThemeConfig(dto.getThemeConfig());
        if (dto.getMenuConfig() != null) app.setMenuConfig(dto.getMenuConfig());

        app = appApplicationRepository.save(app);
        return toDTO(app);
    }

    @Transactional
    public void delete(Long id) {
        if (!appApplicationRepository.existsById(id)) {
            throw new BusinessException(404, "应用不存在");
        }
        appApplicationRepository.deleteById(id);
    }

    @Transactional
    public VersionDTO publish(Long id) {
        AppApplication app = appApplicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "应用不存在"));

        String currentVersion = app.getVersion() != null ? app.getVersion() : "1.0.0";

        AppVersion version = AppVersion.builder()
                .appId(id)
                .version(currentVersion)
                .status("published")
                .publishTime(LocalDateTime.now())
                .build();

        version = appVersionRepository.save(version);

        app.setStatus("published");
        app.setPublishTime(LocalDateTime.now());
        appApplicationRepository.save(app);

        return toVersionDTO(version);
    }

    private ApplicationDTO toDTO(AppApplication app) {
        return ApplicationDTO.builder()
                .id(app.getId())
                .appCode(app.getAppCode())
                .appName(app.getAppName())
                .appType(app.getAppType())
                .appIcon(app.getAppIcon())
                .appDesc(app.getAppDesc())
                .tenantId(app.getTenantId())
                .status(app.getStatus())
                .version(app.getVersion())
                .homePageId(app.getHomePageId())
                .themeConfig(app.getThemeConfig())
                .menuConfig(app.getMenuConfig())
                .publishTime(app.getPublishTime())
                .build();
    }

    private VersionDTO toVersionDTO(AppVersion version) {
        return VersionDTO.builder()
                .id(version.getId())
                .appId(version.getAppId())
                .version(version.getVersion())
                .versionDesc(version.getVersionDesc())
                .pageConfig(version.getPageConfig())
                .dataConfig(version.getDataConfig())
                .flowConfig(version.getFlowConfig())
                .status(version.getStatus())
                .publishTime(version.getPublishTime())
                .build();
    }
}

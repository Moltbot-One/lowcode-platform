package com.elcp.app.service;

import com.elcp.app.dto.PageDTO;
import com.elcp.app.entity.AppPage;
import com.elcp.app.repository.AppPageRepository;
import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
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
public class PageService {

    private final AppPageRepository appPageRepository;

    public PageResult<PageDTO> list(Long appId, String keyword, int page, int size) {
        Page<AppPage> pageResult = appPageRepository.search(appId, keyword,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.ASC, "sortOrder")));

        List<PageDTO> list = pageResult.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, pageResult.getTotalElements(), page, size);
    }

    public PageDTO getById(Long id) {
        AppPage page = appPageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "页面不存在"));
        return toDTO(page);
    }

    public List<PageDTO> listByAppId(Long appId) {
        return appPageRepository.findByAppIdAndDeletedFalseOrderBySortOrderAsc(appId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PageDTO create(PageDTO dto) {
        AppPage page = AppPage.builder()
                .pageCode(dto.getPageCode())
                .pageName(dto.getPageName())
                .pageType(dto.getPageType())
                .appId(dto.getAppId())
                .parentId(dto.getParentId())
                .componentConfig(dto.getComponentConfig())
                .dataConfig(dto.getDataConfig())
                .eventConfig(dto.getEventConfig())
                .styleConfig(dto.getStyleConfig())
                .sortOrder(dto.getSortOrder())
                .isHome(dto.getIsHome() != null ? dto.getIsHome() : false)
                .status(dto.getStatus() != null ? dto.getStatus() : "draft")
                .build();

        page = appPageRepository.save(page);
        return toDTO(page);
    }

    @Transactional
    public PageDTO update(Long id, PageDTO dto) {
        AppPage page = appPageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "页面不存在"));

        if (dto.getPageName() != null) page.setPageName(dto.getPageName());
        if (dto.getPageType() != null) page.setPageType(dto.getPageType());
        if (dto.getParentId() != null) page.setParentId(dto.getParentId());
        if (dto.getComponentConfig() != null) page.setComponentConfig(dto.getComponentConfig());
        if (dto.getDataConfig() != null) page.setDataConfig(dto.getDataConfig());
        if (dto.getEventConfig() != null) page.setEventConfig(dto.getEventConfig());
        if (dto.getStyleConfig() != null) page.setStyleConfig(dto.getStyleConfig());
        if (dto.getSortOrder() != null) page.setSortOrder(dto.getSortOrder());
        if (dto.getIsHome() != null) page.setIsHome(dto.getIsHome());
        if (dto.getStatus() != null) page.setStatus(dto.getStatus());

        page = appPageRepository.save(page);
        return toDTO(page);
    }

    @Transactional
    public void delete(Long id) {
        if (!appPageRepository.existsById(id)) {
            throw new BusinessException(404, "页面不存在");
        }
        appPageRepository.deleteById(id);
    }

    private PageDTO toDTO(AppPage page) {
        return PageDTO.builder()
                .id(page.getId())
                .pageCode(page.getPageCode())
                .pageName(page.getPageName())
                .pageType(page.getPageType())
                .appId(page.getAppId())
                .parentId(page.getParentId())
                .componentConfig(page.getComponentConfig())
                .dataConfig(page.getDataConfig())
                .eventConfig(page.getEventConfig())
                .styleConfig(page.getStyleConfig())
                .sortOrder(page.getSortOrder())
                .isHome(page.getIsHome())
                .status(page.getStatus())
                .build();
    }
}

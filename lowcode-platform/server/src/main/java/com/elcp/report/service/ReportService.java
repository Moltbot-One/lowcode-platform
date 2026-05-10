package com.elcp.report.service;

import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
import com.elcp.report.dto.ChartDTO;
import com.elcp.report.dto.DashboardDTO;
import com.elcp.report.entity.ReportChart;
import com.elcp.report.entity.ReportDashboard;
import com.elcp.report.repository.ReportChartRepository;
import com.elcp.report.repository.ReportDashboardRepository;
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
public class ReportService {

    private final ReportDashboardRepository reportDashboardRepository;
    private final ReportChartRepository reportChartRepository;

    public PageResult<DashboardDTO> listDashboards(String keyword, String status, Long appId, int page, int size) {
        Page<ReportDashboard> dashboardPage = reportDashboardRepository.search(keyword, status, appId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<DashboardDTO> list = dashboardPage.getContent().stream()
                .map(this::toDashboardDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, dashboardPage.getTotalElements(), page, size);
    }

    public DashboardDTO getDashboardById(Long id) {
        ReportDashboard dashboard = reportDashboardRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "仪表盘不存在"));
        return toDashboardDTO(dashboard);
    }

    @Transactional
    public DashboardDTO createDashboard(DashboardDTO dto) {
        ReportDashboard dashboard = ReportDashboard.builder()
                .dashboardName(dto.getDashboardName())
                .dashboardDesc(dto.getDashboardDesc())
                .appId(dto.getAppId())
                .layoutConfig(dto.getLayoutConfig())
                .refreshInterval(dto.getRefreshInterval())
                .status(dto.getStatus() != null ? dto.getStatus() : "draft")
                .build();

        dashboard = reportDashboardRepository.save(dashboard);
        return toDashboardDTO(dashboard);
    }

    @Transactional
    public DashboardDTO updateDashboard(Long id, DashboardDTO dto) {
        ReportDashboard dashboard = reportDashboardRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "仪表盘不存在"));

        if (dto.getDashboardName() != null) dashboard.setDashboardName(dto.getDashboardName());
        if (dto.getDashboardDesc() != null) dashboard.setDashboardDesc(dto.getDashboardDesc());
        if (dto.getAppId() != null) dashboard.setAppId(dto.getAppId());
        if (dto.getLayoutConfig() != null) dashboard.setLayoutConfig(dto.getLayoutConfig());
        if (dto.getRefreshInterval() != null) dashboard.setRefreshInterval(dto.getRefreshInterval());
        if (dto.getStatus() != null) dashboard.setStatus(dto.getStatus());

        dashboard = reportDashboardRepository.save(dashboard);
        return toDashboardDTO(dashboard);
    }

    @Transactional
    public void deleteDashboard(Long id) {
        if (!reportDashboardRepository.existsById(id)) {
            throw new BusinessException(404, "仪表盘不存在");
        }
        reportDashboardRepository.deleteById(id);
    }

    public List<ChartDTO> listCharts(String keyword, String chartType) {
        return reportChartRepository.search(keyword, chartType).stream()
                .map(this::toChartDTO)
                .collect(Collectors.toList());
    }

    public List<ChartDTO> listChartsByDashboardId(Long dashboardId) {
        return reportChartRepository.findByDashboardIdAndDeletedFalse(dashboardId).stream()
                .map(this::toChartDTO)
                .collect(Collectors.toList());
    }

    public ChartDTO getChartById(Long id) {
        ReportChart chart = reportChartRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "图表不存在"));
        return toChartDTO(chart);
    }

    @Transactional
    public ChartDTO createChart(ChartDTO dto) {
        ReportChart chart = ReportChart.builder()
                .chartName(dto.getChartName())
                .chartType(dto.getChartType())
                .dashboardId(dto.getDashboardId())
                .dataSourceConfig(dto.getDataSourceConfig())
                .dimensionConfig(dto.getDimensionConfig())
                .measureConfig(dto.getMeasureConfig())
                .filterConfig(dto.getFilterConfig())
                .styleConfig(dto.getStyleConfig())
                .build();

        chart = reportChartRepository.save(chart);
        return toChartDTO(chart);
    }

    @Transactional
    public ChartDTO updateChart(Long id, ChartDTO dto) {
        ReportChart chart = reportChartRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "图表不存在"));

        if (dto.getChartName() != null) chart.setChartName(dto.getChartName());
        if (dto.getChartType() != null) chart.setChartType(dto.getChartType());
        if (dto.getDashboardId() != null) chart.setDashboardId(dto.getDashboardId());
        if (dto.getDataSourceConfig() != null) chart.setDataSourceConfig(dto.getDataSourceConfig());
        if (dto.getDimensionConfig() != null) chart.setDimensionConfig(dto.getDimensionConfig());
        if (dto.getMeasureConfig() != null) chart.setMeasureConfig(dto.getMeasureConfig());
        if (dto.getFilterConfig() != null) chart.setFilterConfig(dto.getFilterConfig());
        if (dto.getStyleConfig() != null) chart.setStyleConfig(dto.getStyleConfig());

        chart = reportChartRepository.save(chart);
        return toChartDTO(chart);
    }

    @Transactional
    public void deleteChart(Long id) {
        if (!reportChartRepository.existsById(id)) {
            throw new BusinessException(404, "图表不存在");
        }
        reportChartRepository.deleteById(id);
    }

    private DashboardDTO toDashboardDTO(ReportDashboard dashboard) {
        return DashboardDTO.builder()
                .id(dashboard.getId())
                .dashboardName(dashboard.getDashboardName())
                .dashboardDesc(dashboard.getDashboardDesc())
                .appId(dashboard.getAppId())
                .layoutConfig(dashboard.getLayoutConfig())
                .refreshInterval(dashboard.getRefreshInterval())
                .status(dashboard.getStatus())
                .build();
    }

    private ChartDTO toChartDTO(ReportChart chart) {
        return ChartDTO.builder()
                .id(chart.getId())
                .chartName(chart.getChartName())
                .chartType(chart.getChartType())
                .dashboardId(chart.getDashboardId())
                .dataSourceConfig(chart.getDataSourceConfig())
                .dimensionConfig(chart.getDimensionConfig())
                .measureConfig(chart.getMeasureConfig())
                .filterConfig(chart.getFilterConfig())
                .styleConfig(chart.getStyleConfig())
                .build();
    }
}

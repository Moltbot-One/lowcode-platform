package com.elcp.report.controller;

import com.elcp.common.PageResult;
import com.elcp.common.Result;
import com.elcp.report.dto.ChartDTO;
import com.elcp.report.dto.DashboardDTO;
import com.elcp.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "报表管理", description = "Report Management API")
@RestController
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @Operation(summary = "分页查询仪表盘列表")
    @GetMapping("/api/v1/dashboards")
    public Result<PageResult<DashboardDTO>> listDashboards(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long appId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(reportService.listDashboards(keyword, status, appId, page, size));
    }

    @Operation(summary = "根据ID查询仪表盘")
    @GetMapping("/api/v1/dashboards/{id}")
    public Result<DashboardDTO> getDashboardById(@PathVariable Long id) {
        return Result.success(reportService.getDashboardById(id));
    }

    @Operation(summary = "创建仪表盘")
    @PostMapping("/api/v1/dashboards")
    public Result<DashboardDTO> createDashboard(@Valid @RequestBody DashboardDTO dto) {
        return Result.success(reportService.createDashboard(dto));
    }

    @Operation(summary = "更新仪表盘")
    @PutMapping("/api/v1/dashboards/{id}")
    public Result<DashboardDTO> updateDashboard(@PathVariable Long id, @RequestBody DashboardDTO dto) {
        return Result.success(reportService.updateDashboard(id, dto));
    }

    @Operation(summary = "删除仪表盘")
    @DeleteMapping("/api/v1/dashboards/{id}")
    public Result<Void> deleteDashboard(@PathVariable Long id) {
        reportService.deleteDashboard(id);
        return Result.success();
    }

    @Operation(summary = "查询图表列表")
    @GetMapping("/api/v1/charts")
    public Result<List<ChartDTO>> listCharts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String chartType) {
        return Result.success(reportService.listCharts(keyword, chartType));
    }

    @Operation(summary = "根据仪表盘ID查询图表")
    @GetMapping("/api/v1/dashboards/{dashboardId}/charts")
    public Result<List<ChartDTO>> listChartsByDashboardId(@PathVariable Long dashboardId) {
        return Result.success(reportService.listChartsByDashboardId(dashboardId));
    }

    @Operation(summary = "根据ID查询图表")
    @GetMapping("/api/v1/charts/{id}")
    public Result<ChartDTO> getChartById(@PathVariable Long id) {
        return Result.success(reportService.getChartById(id));
    }

    @Operation(summary = "创建图表")
    @PostMapping("/api/v1/charts")
    public Result<ChartDTO> createChart(@Valid @RequestBody ChartDTO dto) {
        return Result.success(reportService.createChart(dto));
    }

    @Operation(summary = "更新图表")
    @PutMapping("/api/v1/charts/{id}")
    public Result<ChartDTO> updateChart(@PathVariable Long id, @RequestBody ChartDTO dto) {
        return Result.success(reportService.updateChart(id, dto));
    }

    @Operation(summary = "删除图表")
    @DeleteMapping("/api/v1/charts/{id}")
    public Result<Void> deleteChart(@PathVariable Long id) {
        reportService.deleteChart(id);
        return Result.success();
    }
}

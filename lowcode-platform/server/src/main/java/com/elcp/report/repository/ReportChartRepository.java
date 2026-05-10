package com.elcp.report.repository;

import com.elcp.report.entity.ReportChart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportChartRepository extends JpaRepository<ReportChart, Long> {

    List<ReportChart> findByDashboardIdAndDeletedFalse(Long dashboardId);

    @Query("SELECT c FROM ReportChart c WHERE c.deleted = false AND " +
            "(:keyword IS NULL OR c.chartName LIKE %:keyword%) AND " +
            "(:chartType IS NULL OR c.chartType = :chartType)")
    List<ReportChart> search(@Param("keyword") String keyword,
                             @Param("chartType") String chartType);
}

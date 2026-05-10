package com.elcp.report.repository;

import com.elcp.report.entity.ReportDashboard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportDashboardRepository extends JpaRepository<ReportDashboard, Long> {

    @Query("SELECT d FROM ReportDashboard d WHERE d.deleted = false AND " +
            "(:keyword IS NULL OR d.dashboardName LIKE %:keyword%) AND " +
            "(:status IS NULL OR d.status = :status) AND " +
            "(:appId IS NULL OR d.appId = :appId)")
    Page<ReportDashboard> search(@Param("keyword") String keyword,
                                 @Param("status") String status,
                                 @Param("appId") Long appId,
                                 Pageable pageable);
}

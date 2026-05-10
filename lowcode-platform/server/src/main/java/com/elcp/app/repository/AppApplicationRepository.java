package com.elcp.app.repository;

import com.elcp.app.entity.AppApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AppApplicationRepository extends JpaRepository<AppApplication, Long> {

    boolean existsByAppCodeAndDeletedFalse(String appCode);

    @Query("SELECT a FROM AppApplication a WHERE a.deleted = false AND " +
            "(:keyword IS NULL OR a.appCode LIKE %:keyword% OR a.appName LIKE %:keyword%) AND " +
            "(:status IS NULL OR a.status = :status) AND " +
            "(:tenantId IS NULL OR a.tenantId = :tenantId)")
    Page<AppApplication> search(@Param("keyword") String keyword,
                                @Param("status") String status,
                                @Param("tenantId") Long tenantId,
                                Pageable pageable);
}

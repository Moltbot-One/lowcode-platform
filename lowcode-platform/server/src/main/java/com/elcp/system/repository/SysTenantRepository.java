package com.elcp.system.repository;

import com.elcp.system.entity.SysTenant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SysTenantRepository extends JpaRepository<SysTenant, Long> {

    boolean existsByTenantCodeAndDeletedFalse(String tenantCode);

    @Query("SELECT t FROM SysTenant t WHERE t.deleted = false AND " +
            "(:keyword IS NULL OR t.tenantCode LIKE %:keyword% OR t.tenantName LIKE %:keyword%) AND " +
            "(:status IS NULL OR t.status = :status)")
    Page<SysTenant> search(@Param("keyword") String keyword,
                           @Param("status") Boolean status,
                           Pageable pageable);
}

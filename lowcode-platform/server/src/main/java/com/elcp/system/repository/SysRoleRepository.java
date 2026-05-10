package com.elcp.system.repository;

import com.elcp.system.entity.SysRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SysRoleRepository extends JpaRepository<SysRole, Long> {

    boolean existsByRoleCodeAndDeletedFalse(String roleCode);

    @Query("SELECT r FROM SysRole r WHERE r.deleted = false AND " +
            "(:keyword IS NULL OR r.roleCode LIKE %:keyword% OR r.roleName LIKE %:keyword%) AND " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:tenantId IS NULL OR r.tenantId = :tenantId)")
    Page<SysRole> search(@Param("keyword") String keyword,
                         @Param("status") Boolean status,
                         @Param("tenantId") Long tenantId,
                         Pageable pageable);
}

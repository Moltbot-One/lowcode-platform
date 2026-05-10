package com.elcp.system.repository;

import com.elcp.system.entity.SysMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SysMenuRepository extends JpaRepository<SysMenu, Long> {

    List<SysMenu> findByDeletedFalseAndStatusTrueOrderBySortOrderAsc();

    List<SysMenu> findByParentIdAndDeletedFalseAndStatusTrueOrderBySortOrderAsc(Long parentId);

    @Query("SELECT m FROM SysMenu m WHERE m.deleted = false AND m.status = true AND " +
            "(:tenantId IS NULL OR m.tenantId = :tenantId) ORDER BY m.sortOrder ASC")
    List<SysMenu> findAllByTenantId(@Param("tenantId") Long tenantId);

    @Query("SELECT m FROM SysMenu m WHERE m.id IN " +
            "(SELECT rm.menuId FROM SysRoleMenu rm WHERE rm.roleId IN :roleIds) " +
            "AND m.deleted = false AND m.status = true ORDER BY m.sortOrder ASC")
    List<SysMenu> findByRoleIds(@Param("roleIds") List<Long> roleIds);
}

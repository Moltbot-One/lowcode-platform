package com.elcp.system.repository;

import com.elcp.system.entity.SysUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SysUserRepository extends JpaRepository<SysUser, Long> {

    Optional<SysUser> findByUsernameAndDeletedFalse(String username);

    boolean existsByUsernameAndDeletedFalse(String username);

    @Query("SELECT u FROM SysUser u WHERE u.deleted = false AND " +
            "(:keyword IS NULL OR u.username LIKE %:keyword% OR u.nickname LIKE %:keyword% OR u.realName LIKE %:keyword%) AND " +
            "(:status IS NULL OR u.status = :status) AND " +
            "(:tenantId IS NULL OR u.tenantId = :tenantId)")
    Page<SysUser> search(@Param("keyword") String keyword,
                         @Param("status") Boolean status,
                         @Param("tenantId") Long tenantId,
                         Pageable pageable);
}

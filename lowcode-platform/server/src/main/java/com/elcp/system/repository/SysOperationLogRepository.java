package com.elcp.system.repository;

import com.elcp.system.entity.SysOperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SysOperationLogRepository extends JpaRepository<SysOperationLog, Long> {

    @Query("SELECT l FROM SysOperationLog l WHERE l.deleted = false AND " +
            "(:keyword IS NULL OR l.username LIKE %:keyword% OR l.operation LIKE %:keyword%) AND " +
            "(:userId IS NULL OR l.userId = :userId)")
    Page<SysOperationLog> search(@Param("keyword") String keyword,
                                 @Param("userId") Long userId,
                                 Pageable pageable);
}

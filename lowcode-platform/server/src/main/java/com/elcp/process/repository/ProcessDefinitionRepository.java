package com.elcp.process.repository;

import com.elcp.process.entity.ProcessDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessDefinitionRepository extends JpaRepository<ProcessDefinition, Long> {

    boolean existsByProcessKeyAndDeletedFalse(String processKey);

    @Query("SELECT p FROM ProcessDefinition p WHERE p.deleted = false AND " +
            "(:keyword IS NULL OR p.processKey LIKE %:keyword% OR p.processName LIKE %:keyword%) AND " +
            "(:status IS NULL OR p.status = :status) AND " +
            "(:appId IS NULL OR p.appId = :appId)")
    Page<ProcessDefinition> search(@Param("keyword") String keyword,
                                   @Param("status") String status,
                                   @Param("appId") Long appId,
                                   Pageable pageable);
}

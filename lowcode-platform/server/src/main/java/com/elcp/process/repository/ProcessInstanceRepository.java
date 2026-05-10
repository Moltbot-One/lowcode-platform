package com.elcp.process.repository;

import com.elcp.process.entity.ProcessInstance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessInstanceRepository extends JpaRepository<ProcessInstance, Long> {

    @Query("SELECT i FROM ProcessInstance i WHERE i.deleted = false AND " +
            "(:keyword IS NULL OR i.processName LIKE %:keyword% OR i.businessKey LIKE %:keyword%) AND " +
            "(:status IS NULL OR i.status = :status) AND " +
            "(:startUserId IS NULL OR i.startUserId = :startUserId)")
    Page<ProcessInstance> search(@Param("keyword") String keyword,
                                 @Param("status") String status,
                                 @Param("startUserId") Long startUserId,
                                 Pageable pageable);
}

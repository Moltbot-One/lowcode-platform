package com.elcp.process.repository;

import com.elcp.process.entity.ProcessTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessTaskRepository extends JpaRepository<ProcessTask, Long> {

    List<ProcessTask> findByProcessInstanceIdAndDeletedFalseOrderByCreateTimeAsc(Long processInstanceId);

    @Query("SELECT t FROM ProcessTask t WHERE t.deleted = false AND " +
            "(:keyword IS NULL OR t.taskName LIKE %:keyword%) AND " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:assigneeId IS NULL OR t.assigneeId = :assigneeId)")
    Page<ProcessTask> search(@Param("keyword") String keyword,
                             @Param("status") String status,
                             @Param("assigneeId") Long assigneeId,
                             Pageable pageable);
}

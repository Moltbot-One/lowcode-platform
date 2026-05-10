package com.elcp.app.repository;

import com.elcp.app.entity.AppPage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppPageRepository extends JpaRepository<AppPage, Long> {

    List<AppPage> findByAppIdAndDeletedFalseOrderBySortOrderAsc(Long appId);

    @Query("SELECT p FROM AppPage p WHERE p.deleted = false AND " +
            "p.appId = :appId AND " +
            "(:keyword IS NULL OR p.pageCode LIKE %:keyword% OR p.pageName LIKE %:keyword%)")
    Page<AppPage> search(@Param("appId") Long appId,
                         @Param("keyword") String keyword,
                         Pageable pageable);
}

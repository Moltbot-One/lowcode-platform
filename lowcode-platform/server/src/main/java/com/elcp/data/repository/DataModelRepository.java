package com.elcp.data.repository;

import com.elcp.data.entity.DataModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DataModelRepository extends JpaRepository<DataModel, Long> {

    boolean existsByModelCodeAndDeletedFalse(String modelCode);

    @Query("SELECT m FROM DataModel m WHERE m.deleted = false AND " +
            "(:keyword IS NULL OR m.modelCode LIKE %:keyword% OR m.modelName LIKE %:keyword%) AND " +
            "(:status IS NULL OR m.status = :status) AND " +
            "(:appId IS NULL OR m.appId = :appId)")
    Page<DataModel> search(@Param("keyword") String keyword,
                           @Param("status") String status,
                           @Param("appId") Long appId,
                           Pageable pageable);
}

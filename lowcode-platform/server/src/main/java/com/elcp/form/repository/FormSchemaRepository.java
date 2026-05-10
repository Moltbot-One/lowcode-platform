package com.elcp.form.repository;

import com.elcp.form.entity.FormSchema;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FormSchemaRepository extends JpaRepository<FormSchema, Long> {

    boolean existsByFormCodeAndDeletedFalse(String formCode);

    @Query("SELECT f FROM FormSchema f WHERE f.deleted = false AND " +
            "(:keyword IS NULL OR f.formCode LIKE %:keyword% OR f.formName LIKE %:keyword%) AND " +
            "(:status IS NULL OR f.status = :status) AND " +
            "(:appId IS NULL OR f.appId = :appId)")
    Page<FormSchema> search(@Param("keyword") String keyword,
                            @Param("status") String status,
                            @Param("appId") Long appId,
                            Pageable pageable);
}

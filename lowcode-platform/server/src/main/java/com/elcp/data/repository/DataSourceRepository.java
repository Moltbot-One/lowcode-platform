package com.elcp.data.repository;

import com.elcp.data.entity.DataSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DataSourceRepository extends JpaRepository<DataSource, Long> {

    @Query("SELECT ds FROM DataSource ds WHERE ds.deleted = false AND " +
            "(:keyword IS NULL OR ds.sourceName LIKE %:keyword%) AND " +
            "(:sourceType IS NULL OR ds.sourceType = :sourceType)")
    Page<DataSource> search(@Param("keyword") String keyword,
                            @Param("sourceType") String sourceType,
                            Pageable pageable);
}

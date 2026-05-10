package com.elcp.data.repository;

import com.elcp.data.entity.DataField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataFieldRepository extends JpaRepository<DataField, Long> {

    List<DataField> findByModelIdAndDeletedFalseOrderBySortOrderAsc(Long modelId);

    void deleteByModelId(Long modelId);
}

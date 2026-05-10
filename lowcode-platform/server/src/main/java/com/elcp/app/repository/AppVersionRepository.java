package com.elcp.app.repository;

import com.elcp.app.entity.AppVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppVersionRepository extends JpaRepository<AppVersion, Long> {

    List<AppVersion> findByAppIdAndDeletedFalseOrderByVersionDesc(Long appId);

    Optional<AppVersion> findTopByAppIdAndDeletedFalseOrderByVersionDesc(Long appId);
}

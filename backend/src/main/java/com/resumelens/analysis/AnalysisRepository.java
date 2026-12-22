package com.resumelens.analysis;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnalysisRepository extends JpaRepository<AnalysisEntity, UUID> {
    Optional<AnalysisEntity> findByInputHash(String inputHash);
    List<AnalysisEntity> findAllByOrderByCreatedAtDesc();
}

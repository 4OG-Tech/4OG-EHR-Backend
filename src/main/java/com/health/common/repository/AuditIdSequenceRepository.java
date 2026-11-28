package com.health.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.AuditIdSequence;

@Repository
public interface AuditIdSequenceRepository extends JpaRepository<AuditIdSequence, Long> {
}

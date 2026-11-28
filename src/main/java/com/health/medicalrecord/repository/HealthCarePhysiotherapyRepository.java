package com.health.medicalrecord.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCarePhysiotherapy;

import jakarta.transaction.Transactional;

@Repository
public interface HealthCarePhysiotherapyRepository extends JpaRepository<HealthCarePhysiotherapy, String> {

    Optional<HealthCarePhysiotherapy> findByHealthCareVisitId(String visitId);

    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCarePhysiotherapy h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);

    boolean existsByHealthCareVisitId(String visitId);
}

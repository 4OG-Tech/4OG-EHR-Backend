package com.health.patient.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.GenderSexual;

@Repository
public interface GenderSexualRepository extends JpaRepository<GenderSexual, String> { 


    @Query(value = "SELECT gs.displayName FROM GenderSexual gs WHERE gs.conceptCode = :conceptCode AND gs.codeTypeId = 'SEXUAL_ORIENTATION'")
    String findDisplayNameByConceptCode(@Param("conceptCode") String conceptCode);
   
}

package com.health.patient.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Race;

@Repository
public interface RaceRepository extends JpaRepository<Race, String> {  

    @Query("SELECT r.conceptName FROM Race r WHERE r.conceptCode = :conceptCode")
    String findConceptNameByCode(@Param("conceptCode") String conceptCode);
}

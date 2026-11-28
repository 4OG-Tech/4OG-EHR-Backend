package com.health.patient.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.BloodGroup;
import com.health.patient.dto.BloodGroupDTO;

@Repository
public interface BloodGroupRepository extends JpaRepository<BloodGroup, String> {

    @Query("SELECT bg.description FROM BloodGroup bg WHERE bg.bloodGroupId = :bloodGroupId")
    String findDescriptionByBloodGroupId(@Param("bloodGroupId") String bloodGroupId);
    
    @Query("SELECT new com.health.patient.dto.BloodGroupDTO(bg.bloodGroupId, bg.description) FROM BloodGroup bg")
    List<BloodGroupDTO> findAllBloodGroups();
}

package com.health.external.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ClaimServiceTypes;

@Repository
public interface ClaimServiceTypesRepository extends JpaRepository<ClaimServiceTypes, String> {
    
    @Query("SELECT c FROM ClaimServiceTypes c WHERE " +
           "UPPER(c.code) LIKE UPPER(CONCAT('%', :searchTerm, '%')) OR " +
           "UPPER(c.serviceTypes) LIKE UPPER(CONCAT('%', :searchTerm, '%'))")
    List<ClaimServiceTypes> findByCodeOrServiceTypesContainingIgnoreCase(@Param("searchTerm") String searchTerm);
}
package com.health.external.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ClaimPlaceOfServiceCode;

@Repository
public interface ClaimPlaceOfServiceCodeRepository extends JpaRepository<ClaimPlaceOfServiceCode, String> {
    
    @Query("SELECT c.name FROM ClaimPlaceOfServiceCode c WHERE c.serviceCode = :serviceCode")
    String findNameByServiceCode(@Param("serviceCode") String serviceCode);


}

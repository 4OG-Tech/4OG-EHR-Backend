package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.medicalrecord.dto.PharmacyEmailListResponseDTO;
import com.health.model.entity.PharmacyEmailList;

public interface PharmacyEmailListRepository extends JpaRepository<PharmacyEmailList, String> {
	
    
    @Query(value = "SELECT PHARMACY_ID, PHARMACY_NAME, USER_LOGIN_ID, CONTACT_NUMBER, COUNTRY_CODE " +
            "FROM PHARMACY_EMAIL_LIST " +
            "WHERE PARTY_ID_FROM = :partyIdFrom " +
            "AND (" +
            "     REPLACE(REPLACE(REPLACE(PHARMACY_NAME, ' ', ''), '(', ''), ')', '') LIKE CONCAT('%', :searchString, '%') " +
            "     OR LOWER(USER_LOGIN_ID) LIKE LOWER(CONCAT('%', :searchString, '%')) " +
            "     OR REPLACE(REPLACE(REPLACE(CONTACT_NUMBER, ' ', ''), '(', ''), ')', '') LIKE CONCAT('%', :searchString, '%') " +
            ") " +
            "ORDER BY LAST_UPDATED_STAMP DESC",
           nativeQuery = true)
    List<PharmacyEmailListResponseDTO> findPharmacyByPartyIdFrom(@Param("partyIdFrom") String partyIdFrom,
                                               @Param("searchString") String searchString); 
    
}

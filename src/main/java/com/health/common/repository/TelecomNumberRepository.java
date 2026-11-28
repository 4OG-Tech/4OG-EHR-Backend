package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.TelecomNumber;

@Repository
public interface TelecomNumberRepository extends JpaRepository<TelecomNumber, String> {
    
	@Query(value = """
            SELECT TN.COUNTRY_CODE, TN.MOBILE_NUMBER 
            FROM PARTY_CONTACT_MECH PCM 
            JOIN CONTACT_MECH CM ON PCM.CONTACT_MECH_ID = CM.CONTACT_MECH_ID 
            JOIN TELECOM_NUMBER TN ON CM.CONTACT_MECH_ID = TN.CONTACT_MECH_ID 
            WHERE CM.CONTACT_MECH_TYPE_ID = 'TELECOM_NUMBER' 
            AND PCM.PARTY_ID = :partyId 
            ORDER BY CM.CREATED_STAMP DESC LIMIT 1
        """, nativeQuery = true)
        List<Object[]> findLatestTelecomByPartyId(@Param("partyId") String partyId);
        
}

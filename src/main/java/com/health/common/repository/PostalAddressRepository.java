package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.PostalAddress;

@Repository
public interface PostalAddressRepository extends JpaRepository<PostalAddress, String> {
        @Query(value = """
    	        SELECT PA.CONTACT_MECH_ID, PA.ADDRESS1, PA.ADDRESS2, PA.CITY, 
    	               PA.POSTAL_CODE, PA.COUNTRY_GEO_ID, PA.STATE_PROVINCE_GEO_ID, PA.NOTES,
    	               SGEO.GEO_NAME AS STATE_NAME, CGEO.GEO_NAME AS COUNTRY_NAME
    	        FROM PARTY_CONTACT_MECH PCM 
    	        JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID 
    	        LEFT JOIN GEO CGEO ON PA.COUNTRY_GEO_ID = CGEO.GEO_ID 
    	        LEFT JOIN GEO SGEO ON PA.STATE_PROVINCE_GEO_ID = SGEO.GEO_ID 
    	        WHERE PCM.PARTY_ID = :partyId
    	    """, nativeQuery = true)
    	List<Object[]> findAddressByPartyId(@Param("partyId") String partyId);

    	@Query(value = """
    	        SELECT DISTINCT CITY 
    	        FROM POSTAL_ADDRESS 
    	        WHERE CONTACT_MECH_ID IN (
    	            SELECT CONTACT_MECH_ID 
    	            FROM CONTACT_MECH 
    	            WHERE CONTACT_MECH_TYPE_ID = 'POSTAL_ADDRESS' 
    	              AND CONTACT_MECH_ID IN (
    	                  SELECT CONTACT_MECH_ID 
    	                  FROM PARTY_CONTACT_MECH 
    	                  WHERE PARTY_ID IN (
    	                      SELECT PARTY_ID 
    	                      FROM PARTY_SUBSCRIPTION_PLAN 
    	                      WHERE SUBSCRIPTION_STATUS IN ('active','trialing')
    	                  )
    	              )
    	        )
    	        AND CITY IS NOT NULL AND CITY != ''
    	        AND (:searchData IS NULL OR CITY LIKE CONCAT('%', :searchData, '%'))
    	        """, nativeQuery = true)
    	    List<String> findLocalitiesBySearch(@Param("searchData") String searchData);

}

package com.health.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.PartyContactMech;
import com.health.model.entity.PartyContactMechIdCK;

@Repository
public interface PartyContactMechRepository  extends JpaRepository<PartyContactMech, PartyContactMechIdCK> {

	@Query(value = """
            SELECT PA.COUNTRY_GEO_ID
            FROM PARTY_CONTACT_MECH PCM
            JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID
            WHERE PCM.PARTY_ID = :partyId
        """, nativeQuery = true)
        Optional<String> findCountryGeoIdByPartyId(@Param("partyId") String partyId);

	
	@Query(value = """
		    SELECT PCM.CONTACT_MECH_ID
		    FROM PARTY_CONTACT_MECH PCM
		    JOIN CONTACT_MECH CM ON PCM.CONTACT_MECH_ID = CM.CONTACT_MECH_ID
		    JOIN POSTAL_ADDRESS PA ON PCM.CONTACT_MECH_ID = PA.CONTACT_MECH_ID
		    WHERE PCM.PARTY_ID = :partyId
		    ORDER BY CM.CREATED_STAMP DESC LIMIT 1
	    """, nativeQuery = true)
	String findByPostalAddressPartyContactMechId(@Param("partyId") String partyId);
	
	
	@Query(value = """
		        SELECT PCM.CONTACT_MECH_ID
		        FROM PARTY_CONTACT_MECH PCM
		        JOIN CONTACT_MECH CM ON PCM.CONTACT_MECH_ID = CM.CONTACT_MECH_ID
		        JOIN TELECOM_NUMBER TN ON PCM.CONTACT_MECH_ID = TN.CONTACT_MECH_ID
		        WHERE PCM.PARTY_ID = :partyId
		        ORDER BY CM.CREATED_STAMP DESC LIMIT 1
	        """, nativeQuery = true)
	String findByTeleComPartyContactMechId(@Param("partyId") String partyId);



	

			

	
}

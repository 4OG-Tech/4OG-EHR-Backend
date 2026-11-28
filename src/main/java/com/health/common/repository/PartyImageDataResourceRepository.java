package com.health.common.repository;

import com.health.model.entity.PartyImageDataResource;
import com.health.model.entity.PartyImageDataResourceIdCK;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PartyImageDataResourceRepository extends JpaRepository<PartyImageDataResource, PartyImageDataResourceIdCK> {

    /**
     * Finds all data resource IDs associated with a given party ID.
     *
     * @param partyId The ID of the party.
     * @return A list of data resource IDs.
     */
	@Query("SELECT pidr.id.dataResourceId FROM PartyImageDataResource pidr WHERE pidr.id.partyId = :partyId")
	String findDataResourceIdByPartyId(@Param("partyId") String partyId);
	
	PartyImageDataResource findByIdPartyIdAndType(String partyId, String type);
	
	@Query("SELECT pidr.id.dataResourceId FROM PartyImageDataResource pidr WHERE pidr.id.partyId = :partyId AND pidr.type = :type")
	String findDataResourceIdByPartyIdAndType(@Param("partyId") String partyId, @Param("type") String type);

	@Query("""
	        SELECT pidr.id.dataResourceId
	        FROM PartyImageDataResource pidr
	        WHERE pidr.id.partyId = :partyId
	          AND pidr.type = :type
	        ORDER BY pidr.lastUpdatedStamp DESC
	        """)
	        List<String> findProfileImagesOrdered(
	            @Param("partyId") String partyId,
	            @Param("type") String type
	        );
}

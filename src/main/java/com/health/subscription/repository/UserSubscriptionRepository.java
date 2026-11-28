package com.health.subscription.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Party;
import com.health.subscription.dto.SubscriptionPlanDetailsDTO;


/**
 * Repository interface for the UserLogin entity.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface UserSubscriptionRepository extends JpaRepository<Party, String> {
    
    @Query(value = """
    		SELECT DISTINCT
    		P.PARTY_ID AS partyId, 
    		CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS name,
    		UL.USER_LOGIN_ID AS email,
    		DATE(PY.CREATED_DATE) AS createdOn,
    		PY.CREATED_DATE
    		FROM PERSON P
    		INNER JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID
    		INNER JOIN USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
    		INNER JOIN PARTY_RELATIONSHIP PR ON P.PARTY_ID = PR.PARTY_ID_TO
    		INNER JOIN PARTY_ROLE PL ON P.PARTY_ID = PL.PARTY_ID
    		WHERE 
    		PR.PARTY_ID_FROM = :partyId
    		AND PL.ROLE_TYPE_ID IN ('HOSPITAL-OWNER','HOSPITAL-ADMIN', 'DOCTOR', 'HOSPITAL-USER','HOSPITAL')
    		ORDER BY 
    		PY.CREATED_DATE DESC;
    		  """, nativeQuery = true)
    	Page<Object[]> findAllSubscriptionUsers(@Param("partyId") String partyId,Pageable pageable);


    @Query("""
	        SELECT new com.health.subscription.dto.SubscriptionPlanDetailsDTO(spn.currencySymbol, spn.amount, spn.planInterval, spn.subscriptionType)
	        FROM PartyFeaturePrice pfp 
	        JOIN SubscriptionPlanNew spn ON pfp.id.featureId = spn.planName 
	        WHERE pfp.id.partyIdTo = :partyId AND spn.geoCountryId = pfp.id.countryGeoId AND spn.subscriptionType = 'STRIPE'
	    """)
    	SubscriptionPlanDetailsDTO findSubscriptionPlanNewDetails(@Param("partyId") String partyId);
    
    @Query("""
	        SELECT new com.health.subscription.dto.SubscriptionPlanDetailsDTO(spn.currencySymbol, spn.amount, spn.planInterval, spn.subscriptionType)
	        FROM PartyFeaturePrice pfp 
	        JOIN SubscriptionPlan spn ON pfp.id.featureId = spn.planName 
	        WHERE pfp.id.partyIdTo = :partyId AND spn.geoCountryId = pfp.id.countryGeoId AND spn.subscriptionType = 'STRIPE'
	    """)
    	SubscriptionPlanDetailsDTO findSubscriptionPlanOldDetails(@Param("partyId") String partyId);

}
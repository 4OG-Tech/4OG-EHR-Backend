package com.health.subscription.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.PartyFeaturePrice;
import com.health.model.entity.PartyFeaturePriceIdCK;

@Repository
public interface PartyFeaturePriceRepository extends JpaRepository<PartyFeaturePrice, PartyFeaturePriceIdCK > {

	@Query("SELECT COUNT(p) FROM PartyFeaturePrice p WHERE p.id.partyIdFrom = :partyIdFrom")
    String countByPartyIdFrom(@Param("partyIdFrom") String partyIdFrom);

	@Query("SELECT p FROM PartyFeaturePrice p WHERE p.id.partyIdTo = :partyIdTo")
	Optional<PartyFeaturePrice> findByPartyIdTo(@Param("partyIdTo") String partyIdTo);
	
	@Modifying
	@Query(value = "UPDATE PARTY_FEATURE_PRICE SET FEATURE_ID = :featureId, COUNTRY_GEO_ID = :countryGeoId, FEATURE_SERVICE = :featureService, FEATURE_STATUS = :featureStatus WHERE PARTY_ID_FROM = :partyIdFrom AND PARTY_ID_TO = :partyIdTo", nativeQuery = true)
	int updateByPartyIdFromAndPartyIdTo(@Param("partyIdFrom") String partyIdFrom, @Param("partyIdTo") String partyIdTo, @Param("featureId") String featureId, @Param("countryGeoId") String countryGeoId, @Param("featureService") String featureService, @Param("featureStatus") String featureStatus);

	@Query("SELECT p.id.featureId FROM PartyFeaturePrice p WHERE p.id.partyIdTo = :partyId")
	String findPlanByPartyId(@Param("partyId") String partyId);
	
    @Query("SELECT p FROM PartyFeaturePrice p WHERE p.id.partyIdFrom = p.id.partyIdTo AND p.id.partyIdFrom = :partyId")
    Optional<PartyFeaturePrice> findByPartyId(@Param("partyId") String partyId);
    
    @Query("SELECT p.id.partyIdTo FROM PartyFeaturePrice p WHERE p.id.partyIdFrom = :partyId")
    List<Object> findByPartyIdForm(@Param("partyId") String partyId);

    @Query("SELECT DISTINCT p.id.partyIdTo FROM PartyFeaturePrice p WHERE p.id.partyIdFrom = :partyId AND p.id.partyIdFrom != p.id.partyIdTo")
    List<String> findSubscriptionUserIdsByOwner(@Param("partyId") String partyId);
    
    @Query("SELECT p.id.countryGeoId FROM PartyFeaturePrice p WHERE p.id.partyIdTo = :partyId")
    String findByPartyCountryCode(@Param("partyId") String partyId);
    
    
    @Modifying
    @Query("UPDATE PartyFeaturePrice p SET p.id.featureId = :updatedFeatureId, " +
           "p.id.countryGeoId = :updatedCountryGeoId, " +
           "p.featureService = :updatedFeatureService " +
           "WHERE p.id.partyIdFrom = :partyIdFrom ")
    int updateFeatureDetails(
            @Param("updatedFeatureId") String updatedFeatureId,
            @Param("updatedCountryGeoId") String updatedCountryGeoId,
            @Param("updatedFeatureService") String updatedFeatureService,
            @Param("partyIdFrom") String partyIdFrom);

    @Modifying
    @Query("UPDATE PartyFeaturePrice p SET p.id.featureId = :featureId, " +
           "p.id.countryGeoId = :countryGeoId, " +
           "p.featureService = :featureService, " +
           "p.featureStatus = :featureStatus " +
           "WHERE p.id.partyIdTo = :partyIdTo")
    int updateFeatureDetailsByPartyIdTo(
            @Param("partyIdTo") String partyIdTo,
            @Param("featureId") String featureId,
            @Param("countryGeoId") String countryGeoId,
            @Param("featureService") String featureService,
            @Param("featureStatus") String featureStatus);

	
}

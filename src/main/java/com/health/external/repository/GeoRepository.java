package com.health.external.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.common.dto.GeoResponseDTO;
import com.health.model.entity.Geo;

@Repository
public interface GeoRepository extends JpaRepository<Geo, String> {

	@Query("SELECT g.geoId FROM Geo g WHERE g.geoType.geoTypeId = 'COUNTRY' AND g.geoCode = :countryCode")
	Optional<String> findGeoIdByCountryCode(@Param("countryCode") String countryCode);
	
	@Query("SELECT g.geoName FROM Geo g WHERE g.geoType.geoTypeId = 'COUNTRY' AND g.abbreviation = :countryCode")
	String findGeoNameByCountryCode(@Param("countryCode") String countryCode);
	
	@Query("SELECT g.geoCode FROM Geo g WHERE g.geoId = :geoId AND g.geoType.geoTypeId = 'COUNTRY'")
	String findGeoCodeByGeoId(@Param("geoId") String geoId);
	
	 @Query(value = """
        SELECT g.GEO_CODE as geoCode, g.GEO_NAME as geoName, g.GEO_TYPE_ID as geoTypeId, 
               g.ABBREVIATION as countryCode, ctc.TELE_CODE as teleCode, g.GEO_ID 
        FROM GEO g
        JOIN COUNTRY_TELE_CODE ctc ON g.GEO_CODE = ctc.COUNTRY_CODE
        WHERE g.GEO_TYPE_ID = 'COUNTRY'
        AND ctc.TELE_CODE IS NOT NULL
        ORDER BY g.GEO_NAME
        """, nativeQuery = true)
    List<Object[]> findGeoWithTeleCodes();
    
    @Query("SELECT new com.health.common.dto.GeoResponseDTO(g.geoId, g.geoName, g.geoCode, " +
	       "gt.geoTypeId, gt.description) " +
	       "FROM Geo g " +
	       "JOIN GeoAssoc ga ON g.geoId = ga.id.geoIdTo " +
	       "JOIN GeoType gt ON g.geoType.geoTypeId = gt.geoTypeId " +
	       "WHERE (g.geoType.geoTypeId = 'STATE' OR g.geoType.geoTypeId = 'PROVINCE') " +
	       "AND ga.id.geoId = :geoId")
	List<GeoResponseDTO> findGeoByGeoId(@Param("geoId") String geoId);

    @Query("SELECT g.geoName FROM Geo g WHERE g.geoId = :geoId AND g.geoType.geoTypeId = :geoTypeId")
    String findCountryAndStateByGeoIdAndGeoType(@Param("geoId") String geoId, @Param("geoTypeId") String geoTypeId);

    @Query("SELECT g.geoId FROM Geo g WHERE LOWER(g.geoName) = LOWER(:geoName) AND g.geoType.geoTypeId = 'COUNTRY'")
	String findCountryGeoIdByGeoName(@Param("geoName") String geoName);
    
    @Query("SELECT g.geoId " +
 	       "FROM Geo g JOIN GeoAssoc ga ON g.geoId = ga.id.geoIdTo " +
 	       "JOIN GeoType gt ON g.geoType.geoTypeId = gt.geoTypeId " +
 	       "WHERE (g.geoType.geoTypeId = 'STATE' OR g.geoType.geoTypeId = 'PROVINCE') " +
 	       "AND ga.id.geoId = :geoId AND LOWER(g.geoName) = LOWER(:geoName)")
 	String findStateGeoIdByCountryGeoIdAndStateName(@Param("geoId") String geoId, @Param("geoName") String geoName);
	
}

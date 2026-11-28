package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareSocial;

@Repository
public interface HealthCareSocialRepository extends JpaRepository<HealthCareSocial, String> {
	@Query("SELECT hcs.healthCareSocialId, hcs.habitType, hcs.description, hcs.snomedCt, " +
		       "hcs.fromDate, hcs.thruDate, hcs.healthCareVisitId, hcs.partyId " +
		       "FROM HealthCareSocial hcs " +
		       "WHERE hcs.partyId = :partyId " +
		       "ORDER BY hcs.healthCareSocialId")
		List<Object[]> findAllSocialByPartyId(@Param("partyId") String partyId);
		
		
		@Query("SELECT hcs.healthCareSocialId, hcs.habitType, hcs.description, hcs.snomedCt, " +
			       "hcs.fromDate, hcs.thruDate, hcs.healthCareVisitId, hcs.partyId, hcs.createdStamp, hcs.lastUpdatedStamp, hcs.userFullName " +
			       "FROM HealthCareSocial hcs " +
			       "WHERE hcs.healthCareVisitId = :visitId " +
			       "ORDER BY hcs.healthCareSocialId")
			List<Object[]> findAllSocialByVisitId(@Param("visitId") String visitId);
			
			boolean existsByHealthCareVisitId(String visitId);

		void deleteByHealthCareSocialId(String socialId);
		
        @Transactional
        @Modifying
        @Query("DELETE FROM HealthCareSocial h WHERE h.healthCareVisitId = :visitId")
        void deleteByVisitId(@Param("visitId") String visitId);
        
        
        @Query("SELECT hcs.healthCareSocialId, hcs.habitType, hcs.description, hcs.snomedCt, " +
        	       "hcs.fromDate, hcs.thruDate, hcs.healthCareVisitId, hcs.partyId " +
        	       "FROM HealthCareSocial hcs " +
        	       "WHERE hcs.partyId = :partyId " +
        	       "AND (:search IS NULL OR LOWER(hcs.description) LIKE LOWER(CONCAT('%', :search, '%')) " +
        	       "     OR LOWER(hcs.snomedCt) LIKE LOWER(CONCAT('%', :search, '%')) " +
        	       "     OR LOWER(hcs.habitType) LIKE LOWER(CONCAT('%', :search, '%'))) " +
        	       "AND (:visitId IS NULL OR :visitId = '' OR hcs.healthCareVisitId < :visitId) " +
        	       "ORDER BY hcs.healthCareSocialId DESC")
        	Page<Object[]> findAllSocialByPartyIdAndSearch(
        	    @Param("partyId") String partyId,
        	    @Param("search") String search,
        	    @Param("visitId") String visitId,
        	    Pageable pageable
        	);



    List<HealthCareSocial> findAllByHealthCareVisitId(String visitId);

}

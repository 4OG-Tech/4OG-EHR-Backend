package com.health.settings.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.health.model.entity.PatientSurveyForm;
import java.time.LocalDateTime;
import java.util.List;

public interface PatientFeedbackFormRepository extends JpaRepository<PatientSurveyForm, Long> {

	@Query("""
	    SELECT 
	        CASE 
	            WHEN p.personalTitle IS NOT NULL AND p.personalTitle != '' 
	                THEN CONCAT(p.personalTitle, '. ', p.firstName, ' ', p.lastName) 
	            ELSE CONCAT(p.firstName, ' ', p.lastName) 
	        END AS patientName,
	        psf.overallExperience AS overallExperience,
	        psf.qualityOfCare AS qualityOfCare,
	        psf.providerCommunication AS providerCommunication,
	        psf.portalCommunication AS portalCommunication,
	        psf.waitTimeSatisfaction AS waitTimeSatisfaction,
	        psf.appointmentScheduling AS appointmentScheduling,
	        psf.improvementSuggestions AS improvementSuggestions,
	        psf.createdTime AS createdTime,
	        psf.surveyId AS surveyId
	    FROM PatientSurveyForm psf
	    JOIN psf.partyRelationship pr
	    JOIN Person p ON psf.partyRelationship.partyIdTo = p.partyId
	    WHERE (:partyIdFrom IS NULL OR pr.partyIdFrom = :partyIdFrom)
	      AND (
	          :search IS NULL OR TRIM(:search) = '' OR
	          REPLACE(
	              UPPER(
	                  CASE 
	                      WHEN p.personalTitle IS NOT NULL AND p.personalTitle <> '' 
	                          THEN CONCAT(p.personalTitle, '. ', p.firstName, ' ', p.lastName) 
	                      ELSE CONCAT(p.firstName, ' ', p.lastName) 
	                  END
	              ), '.', ''
	          ) LIKE CONCAT('%', UPPER(:search), '%')
	      )
	      AND (:fromDate IS NULL OR psf.createdTime >= :fromDate)
	      AND (:toDate IS NULL OR psf.createdTime <= :toDate)
	    ORDER BY psf.createdTime DESC
	""")
   Page<Object[]> findFeedbackListByFilters(
	    @Param("partyIdFrom") String partyIdFrom,
	    @Param("search") String search,
	    @Param("fromDate") LocalDateTime fromDate,
	    @Param("toDate") LocalDateTime toDate,
	    Pageable pageable
	);
	   
   @Query("""
	    SELECT 
	        CASE 
	            WHEN p.personalTitle IS NOT NULL AND p.personalTitle != '' 
	                THEN CONCAT(p.personalTitle, '. ', p.firstName, ' ', p.lastName) 
	            ELSE CONCAT(p.firstName, ' ', p.lastName) 
	        END AS patientName,
	        psf.overallExperience AS overallExperience,
	        psf.qualityOfCare AS qualityOfCare,
	        psf.portalCommunication AS portalCommunication,
	        psf.providerCommunication AS providerCommunication,
	        psf.appointmentScheduling AS appointmentScheduling,
	        psf.waitTimeSatisfaction AS waitTimeSatisfaction,
	        psf.improvementSuggestions AS improvementSuggestions,
	        psf.createdTime AS createdTime,
	        psf.surveyId AS surveyId
	    FROM PatientSurveyForm psf  
	    JOIN Person p ON psf.partyRelationship.partyIdTo = p.partyId
	    WHERE psf.surveyId = :surveyId
	""")
	List<Object[]> findFeedbackDetailBySurveyId(@Param("surveyId") String surveyId);
}

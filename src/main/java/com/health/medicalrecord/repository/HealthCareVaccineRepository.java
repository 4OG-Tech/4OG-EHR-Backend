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

import com.health.medicalrecord.dto.VaccineReminderDTO;
import com.health.model.entity.HealthCareVaccine;

@Repository
public interface HealthCareVaccineRepository extends JpaRepository<HealthCareVaccine, String> {
	@Query("SELECT h.healthCareVisitId FROM HealthCareVaccine h WHERE h.healthCareVaccineId = :vaccineId")
	String findVisitIdByVaccineId(@Param("vaccineId") String vaccineId);
	
	@Query("SELECT v.healthCareVisitId, v.partyId FROM HealthCareVaccine v WHERE v.healthCareVaccineId = :vaccineId")
	List<Object[]> findVisitIdAndPartyIdByVaccineId(@Param("vaccineId") String vaccineId);
	
	@Query(value = """
				SELECT C.SHORT_DESCRIPTION FROM CVX C WHERE C.CVX_CODE = :cvxCode
			""", nativeQuery = true)
	String findByCVXCode(@Param("cvxCode") String cvxCode);

	List<HealthCareVaccine> findByHealthCareVisitId(String visitId);
	
	 @Query("""
		        SELECT hcv FROM HealthCareVaccine hcv
		        WHERE hcv.partyId = :partyId
		        AND hcv.thruDate IS NULL
		        AND ((:visitId IS NULL OR :visitId = '') OR hcv.healthCareVisitId < :visitId)
		        ORDER BY hcv.healthCareVaccineId DESC
		    """)
		    Page<HealthCareVaccine> findUncuredVaccine(
		        @Param("partyId") String partyId,
		        @Param("visitId") String visitId,
		        Pageable pageable
		    );
	
	  @Query("""
		        SELECT hcvr FROM HealthCareVaccine hcvr
		        WHERE hcvr.partyId = :partyId
		        AND hcvr.thruDate IS NOT NULL
		        ORDER BY hcvr.lastUpdatedStamp DESC
		    """)
		    Page<HealthCareVaccine> findCuredVaccine(
		        @Param("partyId") String partyId,
		        @Param("visitId") String visitId,
		        Pageable pageable
		    );
	 
    boolean existsByHealthCareVisitId(String visitId);

    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCareVaccine h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);
    
    @Query("SELECT new com.health.medicalrecord.dto.VaccineReminderDTO(p.firstName, p.lastName, h.partyId, h.doctorPartyId, h.reminderDate) " +
            "FROM HealthCareVaccine h JOIN Person p ON h.partyId = p.partyId " +
            "WHERE h.reminderDate IS NOT NULL")
    List<VaccineReminderDTO> findAllWithReminderDate();
    
}

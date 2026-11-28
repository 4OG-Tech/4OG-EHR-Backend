package com.health.medicalrecord.repository;

import com.health.model.entity.HealthCareGoals;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HealthCareGoalsRepository extends JpaRepository<HealthCareGoals, String> {

	@Query("SELECT h.healthCareVisitId FROM HealthCareGoals h WHERE h.healthCareGoalId = :healthCareGoalId")
	String findHealthCareVisitIdByHealthCareGoalId(@Param("healthCareGoalId") String healthCareGoalId);

	@Query("SELECT h.healthCareGoalId, h.healthCareVisitId, h.partyId, h.fromDate, h.thruDate, h.goals, DATE_FORMAT(h.createdStamp, '%Y-%m-%d %H:%i:%s') AS createdStamp, DATE_FORMAT(h.lastUpdatedStamp, '%Y-%m-%d %H:%i:%s') AS lastUpdatedStamp, h.userFullName FROM HealthCareGoals h WHERE h.healthCareVisitId = :visitId")
	List<Object[]> findByHealthCareVisitId(@Param("visitId") String visitId);
	
	@Query("SELECT h.healthCareGoalId, h.healthCareVisitId, h.partyId, h.fromDate, h.thruDate, h.goals " +
		       "FROM HealthCareGoals h " +
		       "WHERE h.partyId = :patientId " +
		       "AND (:status IS NULL OR LOWER(h.status) = LOWER(:status))")
		Page<Object[]> findCuredGoals(@Param("patientId") String patientId,
		                                               @Param("status") String status,
		                                               Pageable pageable);

		@Query("SELECT h.healthCareGoalId, h.healthCareVisitId, h.partyId, h.fromDate, h.thruDate, h.goals " +
		       "FROM HealthCareGoals h " +
		       "WHERE h.partyId = :patientId " +
		       "AND (:status IS NULL OR LOWER(h.status) = LOWER(:status)) " +
		       "AND ((:visitId IS NULL OR :visitId = '') OR h.healthCareVisitId < :visitId)")
		Page<Object[]> findUnCuredGoals(@Param("patientId") String patientId,
		                                             @Param("status") String status,
		                                             @Param("visitId") String visitId,
		                                             Pageable pageable);

		
    @Query("SELECT g.healthCareVisitId, g.partyId FROM HealthCareGoals g WHERE g.healthCareGoalId = :goalId")
    List<Object[]> findVisitIdAndPartyIdByGoalId(@Param("goalId") String goalId);
    
    List<HealthCareGoals> findAllByHealthCareVisitId(String healthCareVisitId);

}
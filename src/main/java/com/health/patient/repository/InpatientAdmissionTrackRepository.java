package com.health.patient.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.InpatientAdmissionTrack;

@Repository
public interface InpatientAdmissionTrackRepository extends JpaRepository<InpatientAdmissionTrack, String> {

    @Modifying
    @Query("""
        UPDATE InpatientAdmissionTrack iat
        SET iat.roomNo = :roomNo, iat.bedNo = :bedNo
        WHERE iat.inpatientAdmission.admissionId = :admissionId
        """)
    void updateRoomAndBedNo(
        @Param("admissionId") String admissionId,
        @Param("roomNo") String roomNo,
        @Param("bedNo") String bedNo);
    
    boolean existsByHealthCareVisitId(String healthCareVisitId);
    
    @Query("SELECT iat.inpatientAdmission.admissionId FROM InpatientAdmissionTrack iat WHERE iat.healthCareVisitId = :healthCareVisitId")
    String findAdmissionIdByHealthCareVisitId(@Param("healthCareVisitId") String healthCareVisitId);
    
	
//	@Query("SELECT t.healthCareVisitId FROM InpatientAdmissionTrack t WHERE t.inpatientAdmission = :inpatientAdmission")
//	List<String> findVisitIdByAdmissionId(@Param("admissionId") String inpatientAdmission);

    @Query("SELECT t.healthCareVisitId FROM InpatientAdmissionTrack t " +
    	       "WHERE t.inpatientAdmission.admissionId = :admissionId")
    	List<String> findVisitIdByAdmissionId(@Param("admissionId") String admissionId);

}

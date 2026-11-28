package com.health.medicalrecord.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.CustomFormList;
import com.health.model.entity.HealthCareCustomFormList;


@Repository
public interface HealthCareCustomFormListRepository extends JpaRepository<HealthCareCustomFormList, String> {

    Optional<HealthCareCustomFormList> findByFormListIdAndHealthCareVisitIdAndPartyId(
            String formListId, String healthCareVisitId, String partyId);

    int deleteByFormListIdAndHealthCareVisitIdAndPartyId(
            String formListId, String healthCareVisitId, String partyId);
    
    @Query("SELECT hc FROM HealthCareCustomFormList hc WHERE hc.healthCareVisitId = :visitId")
	List<HealthCareCustomFormList> getFormsByVisitId(@Param("visitId") String visitId);
    
    @Query("SELECT cf FROM HealthCareCustomFormList cf " +
    	       "WHERE cf.parentId = :parentId " +
    	       "ORDER BY cf.formListId")
    	List<HealthCareCustomFormList> getFormsCustomerByPartyId(@Param("parentId") String parentId);

}


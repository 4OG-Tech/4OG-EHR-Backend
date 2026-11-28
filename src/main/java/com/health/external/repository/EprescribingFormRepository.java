package com.health.external.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.external.dto.EprescribingUserResponseDTO;
import com.health.model.entity.EprescribingForm;

@Repository
public interface EprescribingFormRepository extends JpaRepository<EprescribingForm, String> {
	
	@Query("SELECT new com.health.external.dto.EprescribingUserResponseDTO(" +
		       "e.ePrescribingFormId, e.partyId, e.firstName, e.lastName, e.clientName, e.userLoginId, e.mobileNumber, e.birthDate, " +
		       "e.licenseNo, e.dea, e.npi, e.epcsStatus, e.ePrescribingStatus, e.progressStage) " +
		       "FROM EprescribingForm e WHERE e.partyIdFrom = :partyIdFrom")
	List<EprescribingUserResponseDTO> getEprescribingUsers(@Param("partyIdFrom") String partyIdFrom);
	
	@Modifying
    @Transactional
    @Query("UPDATE EprescribingForm e SET e.ePrescribingStatus = 'Form_Submitted', e.progressStage = 3 " +
           "WHERE e.partyIdFrom = :partyIdFrom AND e.ePrescribingStatus = 'Not_Submitted'")
	int updateFormStatusByPartyIdFrom(@Param("partyIdFrom") String partyIdFrom);
	
	@Modifying
    @Transactional
    @Query("UPDATE EprescribingForm e SET e.birthDate = :birthDate, e.licenseNo = :ssn, e.dea = :dea, e.npi = :npi, e.epcsStatus = :epcs WHERE e.partyId = :partyId")
	int updateUserForm(
	        @Param("birthDate") LocalDate birthDate,
	        @Param("ssn") String ssn,
	        @Param("dea") String dea,
	        @Param("npi") String npi,
	        @Param("epcs") String epcs,
	        @Param("partyId") String partyId
	    );
	
	@Modifying
    @Transactional
    @Query("UPDATE EprescribingForm e SET e.idMe = :idMe, e.progressStage = :progressStage WHERE e.partyId = :partyId")
    int updateIdMeAndProgressStage(@Param("idMe") String idMe,
                                   @Param("progressStage") String progressStage,
                                   @Param("partyId") String partyId);
	
    Optional<EprescribingForm> findByPartyId(String partyId);


}

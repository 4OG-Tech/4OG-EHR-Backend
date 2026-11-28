package com.health.patient.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, String> {
	
		@Query("SELECT tn.contactNumber, tn.countryCode FROM PartyContactMech pcm INNER JOIN TelecomNumber tn ON pcm.id.contactMechId = tn.contactMechId WHERE pcm.id.partyId = :partyId")
		List<Object[]> findSecondaryNumberByPartyId(@Param("partyId") String partyId);
		
		@Query("SELECT g.geoId FROM Geo g WHERE g.geoType.geoTypeId = 'COUNTRY' AND g.geoCode = :geoCode")
		String findCountryCodeByCode(@Param("geoCode") String code);

		Optional<Patient> findByPartyId(String partyId);
		
		@Query("SELECT p.partyId, pt.status.statusId FROM UserLogin u JOIN Person p ON p.partyId = u.party.partyId JOIN Party pt ON p.partyId = pt.partyId WHERE u.primaryPhone = :primaryPhone AND p.firstName = :firstName AND p.lastName = :lastName")
		List<Object[]> existsPatientByNameAndPhone(@Param("firstName") String firstName, @Param("lastName") String lastName, @Param("primaryPhone") String primaryPhone);
		
		@Query(value = "SELECT p.CREATED_STAMP, p.PARTY_ID, p.BIRTH_DATE, p.GENDER, pt.BLOOD_GROUP_ID FROM PERSON p JOIN PATIENT pt ON p.PARTY_ID = pt.PARTY_ID WHERE p.PARTY_ID = :partyId", nativeQuery = true)
		List<Object[]> findPatientQuickInfoByPartyId(@Param("partyId") String partyId);

	@Query("SELECT p.patientType FROM Patient p WHERE p.partyId = :partyId")
	String findPatientTypeByPartyId(@Param("partyId") String partyId);
}
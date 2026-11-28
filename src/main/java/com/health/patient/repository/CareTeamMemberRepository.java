package com.health.patient.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.model.entity.CareTeamMember;

public interface CareTeamMemberRepository extends JpaRepository<CareTeamMember, String> {

	boolean existsByPatientPartyIdAndCareTeamMemberPartyId(String patientPartyId, String careTeamMemberPartyId);

	CareTeamMember findByPatientPartyIdAndCareTeamMemberPartyId(String partyId, String careTeamMemberPartyId);
	
	List<CareTeamMember> findByPatientPartyId(String partyId);
}

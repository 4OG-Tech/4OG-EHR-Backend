package com.health.patient.dto;

import lombok.Data;
import java.util.List;

import com.health.common.dto.ProfileImgDTO;
import com.health.external.dto.InsuranceInformationResponceDTO;

/**
 * Merged DTO for Patient Profile API response.
 */
@Data
public class PatientProfileResponseDTO {
    private PatientProfileDTO personalInformation;
    private PatientContactDTO contact;
    private List<CareTeamMemberDTO> careTeamMembers;
    private List<PatientUpcomingAppointmentsDTO> upcomingAppointments;
    private List<PatientsOrganizationContactDTO> organizationContacts;  // New field
    private ProfileImgDTO profileImage;
    private String patientDemographics;
    private List<InsuranceInformationResponceDTO> insuranceInformation;

}

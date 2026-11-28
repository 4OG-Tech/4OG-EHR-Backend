package com.health.medicalrecord.service;

import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.external.service.SendMailAsync;
import com.health.medicalrecord.dto.PharmacyEmailListDTO;
import com.health.medicalrecord.dto.PharmacyEmailListResponseDTO;
import com.health.medicalrecord.dto.SendEmailPharmacyDTO;

import com.health.model.entity.PharmacyEmailList;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import com.health.medicalrecord.repository.HealthCareDrugRepository;
import com.health.medicalrecord.repository.HealthCarePharmacyEmailRepository;
import com.health.medicalrecord.repository.PharmacyEmailListRepository;


import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PharmacyEmailListService {

    private final PharmacyEmailListRepository repository;
	private final CommonService commonService;

	private final HealthCareDrugRepository healthCareDrugRepository;
    private final HealthCarePharmacyEmailRepository healthCarePharmacyEmailRepository;
    private final UserLoginRepository userLoginRepository;
    private final PersonRepository personRepository;
    private final SendMailAsync sendMailAsync;
    
    public String addPharmacy(PharmacyEmailListDTO dto) {
        PharmacyEmailList entity = new PharmacyEmailList();
		String pharmacyId = commonService.getNextSequenceValue("HEALTH_CARE_PHARMACY_EMAIL_ID");
		String partyIdFrom = CurrentUserUtils.getPartyId();
        entity.setPharmacyId(pharmacyId);
        entity.setPharmacyName(dto.getPharmacyName());
        entity.setPartyIdFrom(partyIdFrom);
        entity.setUserLoginId(dto.getUserLoginId());
        entity.setContactNumber(dto.getContactNumber());
        entity.setCountryCode(dto.getMobileCountryCode());
        repository.save(entity);
        return "Pharmacy Added successfully";
    }

    public String updatePharmacy(String pharmacyId, PharmacyEmailListDTO dto) {
        Optional<PharmacyEmailList> optional = repository.findById(pharmacyId);
        if (optional.isPresent()) {
            PharmacyEmailList entity = optional.get();
            entity.setPharmacyName(dto.getPharmacyName());
            entity.setUserLoginId(dto.getUserLoginId());
            entity.setContactNumber(dto.getContactNumber());
            entity.setCountryCode(dto.getMobileCountryCode());
            repository.save(entity);
            return "Pharmacy updated successfully";
        }
        throw new RuntimeException("Pharmacy not found");
    }

    public List<PharmacyEmailListResponseDTO> getPharmacies(String search) {
    	String partyIdFrom = CurrentUserUtils.getPartyId();
    	
    	String searchString = "";
        if (!Utils.isEmpty(search)) {
            searchString = search.replaceAll("[^a-zA-Z0-9@._\\-]", "");
        }
    	
        List<PharmacyEmailListResponseDTO> list = repository.findPharmacyByPartyIdFrom(partyIdFrom, searchString);
        return list.stream().map(entity -> {
            PharmacyEmailListResponseDTO dto = new PharmacyEmailListResponseDTO();
            dto.setPharmacyId(entity.getPharmacyId());
            dto.setPharmacyName(entity.getPharmacyName());
            dto.setUserLoginId(entity.getUserLoginId());
            dto.setContactNumber(entity.getContactNumber());
            dto.setCountryCode(entity.getCountryCode());
            return dto;
        }).toList();
    }

    public String deletePharmacy(String pharmacyId) {
        if (repository.existsById(pharmacyId)) {
            repository.deleteById(pharmacyId);
            return "Pharmacy deleted successfully";
        }
        throw new RuntimeException("Pharmacy not found");
    }
    

    public ResponseEntity<Object> sendEmailDrugsToPharmacy(SendEmailPharmacyDTO dto) {
          
          dto.setDoctorPartyId(CurrentUserUtils.getPartyId());
          
          if (dto.getHealthCareVisitId().isEmpty() || dto.getHealthCareVisitId() == null) {
              throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"VisitId is missing");
          }
          
          List<Object[]> resultList = healthCareDrugRepository.findSimpleMedicationDetailsByVisitId(dto.getHealthCareVisitId());
          if (resultList == null || resultList.isEmpty()) {
              throw new GlobalException(ResponseMessage.NOT_FOUND, "No medications found.");
          }
          
          
          List<Object[]> getPatientName = personRepository.findPersonNameByPartyId(dto.getPatientPartyId());
          List<Object[]> patientDetail = personRepository.findSexualOrientationAndBirthDate(dto.getPatientPartyId());
          dto.setPatientEmail(userLoginRepository.findOnlyUserLoginId(dto.getPatientPartyId()));

          if (!Utils.isEmpty(getPatientName)) {
        	  Object[] nameRow = getPatientName.get(0);
        	  dto.setPatientFirstName((String)nameRow[0]);
              dto.setPatientLastName((String)nameRow[1]);
              dto.setFormattedPatientPartyId(Utils.formatPartyId(dto.getPatientPartyId()));
          }
          
          if (patientDetail != null) {
               Object[] detail = patientDetail.get(0);
              String code = !Utils.isEmpty(detail[0]) ? detail[0].toString() : "";
              
              String gender;
              if (code.equals("F")) {
                  gender = "Female";
              } else if (code.equals("M")) {
                  gender = "Male";
              } else if (code.equals("O")) {
                  gender = "Others";
              } else {
                  gender = "-";
              }
              
              LocalDate birthDate = detail[1] != null ? ((java.sql.Date) detail[1]).toLocalDate() : null;
              
             dto.setPatientAge(birthDate != null ? Utils.calculateAge(birthDate) : "-");
             dto.setPatientGender(gender);                                                                
          }
          
          List<Object[]> getDoctorName = personRepository.findPersonNameByPartyId(CurrentUserUtils.getPartyId());
          dto.setDoctorName(commonService.formatFullName(getDoctorName.get(0)));

          Optional<PharmacyEmailList> pharmacyInfo = healthCarePharmacyEmailRepository.findByPharmacyIdAndPartyIdFrom(dto.getPharmacyId(), dto.getDoctorPartyId());
          if (!pharmacyInfo.isPresent()) 
             throw new GlobalException(ResponseMessage.NOT_FOUND, "Pharmacy details not found.");

          PharmacyEmailList pharmacyDetails = pharmacyInfo.get();
          dto.setPharmacyName(pharmacyDetails.getPharmacyName());
          dto.setPharmacyEmail(pharmacyDetails.getUserLoginId());
          String phone = pharmacyDetails.getCountryCode()+pharmacyDetails.getContactNumber();
          dto.setPharmacyPhone(Utils.getFormatedPhoneNumber(phone, pharmacyDetails.getCountryCode()));
          
          try {
              sendMailAsync.sendEmailPharmacyMailAsync(dto);
              if(!Utils.isEmpty(dto.getPatientEmail())) 
                  sendMailAsync.sendEmailPharmacyPatientMailAsync(dto);                    
          } catch (Exception e) {

      }

          
          return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.EMAIL_PHARMACY_SUCCESS)); 
  }
}

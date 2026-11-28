package com.health.medicalrecord.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareVaccineAssignDTO;
import com.health.medicalrecord.dto.HealthCareVaccineDTO;
import com.health.medicalrecord.dto.HealthCareVaccineResponseDTO;
import com.health.medicalrecord.repository.HealthCareVaccineAssignRepository;
import com.health.medicalrecord.repository.HealthCareVaccineRepository;
import com.health.model.entity.HealthCareVaccine;
import com.health.model.entity.HealthCareVaccineAssign;
import com.health.patient.repository.PatientRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;
import com.health.common.repository.ModuleLabelRepository;
@Service
@RequiredArgsConstructor
public class HealthCareVaccineService {

    private final CommonService commonService;
    private final HealthCareVaccineRepository healthCareVaccineRepo;
	private final HealthCareVisitService healthCareVisitService;
    private final PatientRepository patientRepository;
    private final HealthCareVisitRepository healthCareVisitRepository;
    private final HealthCareVaccineAssignRepository healthCareVaccineAssignRepo;
    private final HealthCareAuditService auditService;
    private final MedicalrecordLabelService medicalrecordLabelService;
    private final ModuleLabelRepository moduleLabelRepository;
    
    private static final String MODULE_NAME = "Vaccine";
    
    public ResponseEntity<Object> saveVaccine(HealthCareVaccineDTO dto) {
        String vaccineId = "";
		String action = "";
        boolean isNewVaccine = false;
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String doctorPartyId = CurrentUserUtils.getPartyId();
        String scheduleType = Utils.isEmpty(dto.getVaccinationSchedule()) ? "" : dto.getVaccinationSchedule().replaceAll("\\s+", "").toLowerCase();
        dto.setDoctorPartyId(doctorPartyId);
        
            // check Vaccine Id
            if (Utils.isEmpty(dto.getVaccineId())) {
            	if (!Utils.isEmpty(dto.getCvxCode()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) 
	        		throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
        	
            vaccineId = commonService.getNextSequenceValue("HEALTH_CARE_VACCINE");
            isNewVaccine = true;
            action = "Create";
            dto.setVaccineId(vaccineId);
        } else if(!healthCareVaccineRepo.existsById(dto.getVaccineId())) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Vaccine Id not found.");
        }
        else {
            vaccineId = dto.getVaccineId();
            action = "Update";
            String existingVisitId = healthCareVaccineRepo.findVisitIdByVaccineId(vaccineId);
            if (Utils.isEmpty(dto.getVisitId())) {
                dto.setVisitId(existingVisitId);
            } 
        }

       // Check Patient
        if (Utils.isEmpty(dto.getPatientPartyId())) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
	    else if (!patientRepository.existsById(dto.getPatientPartyId())) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");
        // Check Visit ID
        
        String visitId = Utils.isEmpty(dto.getVisitId())
				? healthCareVisitService.createHealthRecord(dto.getPatientPartyId())
				:healthCareVisitService.updateHealthRecord(dto.getVisitId());
        dto.setVisitId(visitId);
        
       //Check cvx and Description
        if (Utils.isEmpty(dto.getCvxCode()) && Utils.isEmpty(dto.getDescription())) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Vaccine Code Cannot be empty.");
        }
        if ("true".equalsIgnoreCase(dto.getIsNew())) {
        	if (Utils.isEmpty(scheduleType)) {
                dto.setVaccinationSchedule("dateOfVaccine");
            } else if (!scheduleType.equalsIgnoreCase("dateOfVaccine") &&
                       !scheduleType.equalsIgnoreCase("nextDoseDate")) {
                throw new GlobalException(ResponseMessage.NOT_FOUND, "Vaccination schedule must be either 'Date Of Vaccine' or 'Next Dose Date'.");
            }
        	
        	// Validate vaccine date (default to today if empty)
            
            LocalDate vaccineDate = Utils.isEmpty(dto.getVaccineDate()) ? LocalDate.now() : LocalDate.parse(dto.getVaccineDate(), dateFormatter);
            if (scheduleType.equalsIgnoreCase("dateOfVaccine")) {
                if (vaccineDate.isAfter(LocalDate.now())) {
                    throw new GlobalException(ResponseMessage.INVALID_DATE, "Vaccine date cannot be in the future for 'Date of Vaccine'.");
                }
            } else if (scheduleType.equalsIgnoreCase("nextDoseDate")) {
                if (vaccineDate.isBefore(LocalDate.now())) {
                    throw new GlobalException(ResponseMessage.INVALID_DATE, "Vaccine date must be today or later for 'Next Dose Date'.");
                }
            } else {
                throw new GlobalException(ResponseMessage.NOT_FOUND, "Vaccination schedule must be either 'Date Of Vaccine' or 'Next Dose Date'.");
            }

          // Validate that manufacturing date is strictly before vaccine date
            if (!Utils.isEmpty(dto.getManufactureDate()) && !Utils.isEmpty(dto.getVaccineDate())) {
                LocalDate manufacturingDate = LocalDate.parse(dto.getManufactureDate(), dateFormatter);
                LocalDate checkVaccineDate = LocalDate.parse(dto.getVaccineDate(), dateFormatter);
                if (!manufacturingDate.isBefore(checkVaccineDate)) {
                    throw new GlobalException(ResponseMessage.INVALID_DATE, "Manufacturing date must be before vaccine date.");
                }
            }

            if (!Utils.isEmpty(dto.getExpiryDate()) && !Utils.isEmpty(dto.getVaccineDate())) {
                LocalDate expiryDate = LocalDate.parse(dto.getExpiryDate(), dateFormatter);
                LocalDate checkVaccineDate = LocalDate.parse(dto.getVaccineDate(), dateFormatter);
                
                if (expiryDate.isBefore(checkVaccineDate)) {
                    throw new GlobalException(ResponseMessage.INVALID_DATE, "Expiry date must be same or after vaccine date.");
                }
            }
            
            // Validate administration route (must be one of the allowed values)
            List<String> allowedRoutes = Arrays.asList("Subcutaneous Injection", "Intramuscular Injection", "Intradermal Injection", "Oral Administration", "Intranasal Spray");
            if (Utils.isEmpty(dto.getAdministrationRoute()) || !allowedRoutes.contains(dto.getAdministrationRoute())) {
                throw new GlobalException(ResponseMessage.NOT_FOUND, "Invalid or missing administration route.");
            }
           
         // Validate status (must be either "Active" or "Inactive" or null)
            if (!Utils.isEmpty(dto.getStatus()) && !Arrays.asList("active", "inactive").contains(dto.getStatus())) {
                throw new GlobalException(ResponseMessage.NOT_FOUND, "Invalid status.");
            }
        }        

        // Create or update vaccine entity
        HealthCareVaccine entity = new HealthCareVaccine();
        entity.setHealthCareVaccineId(vaccineId);
        entity.setPartyId(dto.getPatientPartyId());
        entity.setHealthCareVisitId(visitId);
        entity.setCvxCode(dto.getCvxCode());
        entity.setDescription(dto.getDescription());
        entity.setVaccineName(dto.getVaccineName());
        entity.setDosage(dto.getDosage());
        entity.setAdministrationRoute(dto.getAdministrationRoute());
        entity.setManufacturingDate(Utils.isEmpty(dto.getManufactureDate()) ? null : LocalDate.parse(dto.getManufactureDate(), dateFormatter));
        entity.setExpiryDate(Utils.isEmpty(dto.getExpiryDate()) ? null : LocalDate.parse(dto.getExpiryDate(), dateFormatter));
        entity.setNotes(dto.getNotes());
        entity.setBatchNo(dto.getBatchNo());
        entity.setDoctorPartyId(doctorPartyId);
        entity.setStatus(dto.getStatus());
        entity.setUserFullName(CurrentUserUtils.getFullName());
        
        if ("true".equalsIgnoreCase(dto.getIsNew())) {
        	  if ("dateofvaccine".equals(scheduleType)) {
                  entity.setVaccineDate(Utils.isEmpty(dto.getVaccineDate()) ? null : LocalDate.parse(dto.getVaccineDate(), dateFormatter).atStartOfDay());
              }else if ("nextdosedate".equals(scheduleType)) {
                  entity.setReminderDate(Utils.isEmpty(dto.getVaccineDate()) ? null : LocalDate.parse(dto.getVaccineDate(), dateFormatter).atStartOfDay());
              }
        } else {
        	 entity.setVaccineDate(Utils.isEmpty(dto.getVaccineDate()) ? null : LocalDate.parse(dto.getVaccineDate(), dateFormatter).atStartOfDay());
        }
        
     
        healthCareVaccineRepo.save(entity);
        if ("true".equalsIgnoreCase(dto.getAddFavourites())) {
            HealthCareVaccineAssignDTO favDto = new HealthCareVaccineAssignDTO();
            favDto.setCvxCode(dto.getCvxCode());
            favDto.setVaccineName(dto.getVaccineName());
            favDto.setDescription(dto.getDescription()); // or custom field if needed
            
            saveFavouriteVaccine(favDto);
            
            List<String> labels = dto.getLabels();
            medicalrecordLabelService.saveLabels(favDto.getHealthCareVaccineAssignId(), "VACCINE", labels);
        }

        auditService.ehrAuditLog(MODULE_NAME, action, visitId,dto.getPatientPartyId(), vaccineId);

        if (isNewVaccine) {
        	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
        } else {
        	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
        }
       
    }

    public List<HealthCareVaccineResponseDTO> getVaccineByVisitId(String visitId) {
        if (Utils.isEmpty(visitId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Visit ID is missing.");
        }
	        if (!healthCareVisitRepository.existsById(visitId)) {
	            throw new GlobalException(ResponseMessage.NOT_FOUND, "Visit ID not found.");
	        }
        List<HealthCareVaccine> vaccineList = healthCareVaccineRepo.findByHealthCareVisitId(visitId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        return vaccineList.stream().map(entity -> {
            HealthCareVaccineResponseDTO dto = new HealthCareVaccineResponseDTO();
            dto.setVaccineId(entity.getHealthCareVaccineId());
            dto.setPatientPartyId(entity.getPartyId());
            dto.setVisitId(entity.getHealthCareVisitId());
            dto.setCvxCode(entity.getCvxCode());
            dto.setVaccineName(entity.getVaccineName());
            dto.setDosage(entity.getDosage());
            dto.setAdministrationRoute(entity.getAdministrationRoute());
            String description = entity.getDescription();
            if (Utils.isEmpty(description) && !Utils.isEmpty(entity.getCvxCode())) {
                description = healthCareVaccineRepo.findByCVXCode(entity.getCvxCode());
            }
            dto.setDescription(description);
            dto.setNotes(entity.getNotes());
            dto.setBatchNo(entity.getBatchNo());
            dto.setDoctorPartyId(entity.getDoctorPartyId());
            dto.setStatus(entity.getStatus());
            dto.setManufactureDate(entity.getManufacturingDate() != null ? entity.getManufacturingDate().toString() : null);
            dto.setExpiryDate(entity.getExpiryDate() != null ? entity.getExpiryDate().toString() : null);
            dto.setCreatedStamp(entity.getCreatedStamp() != null ? entity.getCreatedStamp().toString() : null);
            dto.setLastUpdatedStamp(entity.getLastUpdatedStamp() != null ? entity.getLastUpdatedStamp().toString() : null);
            dto.setUserFullName(entity.getUserFullName());

            if (entity.getVaccineDate() != null) {
                dto.setVaccineDate(entity.getVaccineDate().format(formatter));
                dto.setVaccinationSchedule("dateOfVaccine");
            } else if (entity.getReminderDate() != null) {
                dto.setVaccineDate(entity.getReminderDate().format(formatter));
                dto.setVaccinationSchedule("nextDoseDate");
            }
            
            Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getVaccineId(), "VACCINE");
            dto.setLabels(labLabels);



            return dto;
        }).collect(Collectors.toList());

    }

	public ResponseDTO<Object> deleteVaccine(String vaccineId) {
    if (Utils.isEmpty(vaccineId)) 
        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Vaccine ID is required.");
    else if(!healthCareVaccineRepo.existsById(vaccineId)) 
    	throw new GlobalException(ResponseMessage.NOT_FOUND, "Vaccine data not found with ID: " + vaccineId);
    
    Object[] auditInfo = healthCareVaccineRepo.findVisitIdAndPartyIdByVaccineId(vaccineId).get(0);
    if (auditInfo == null || auditInfo.length != 2) {
        throw new GlobalException(ResponseMessage.NOT_FOUND, "Failed to fetch visit or party data for vaccine ID: " + vaccineId);
    }

    String visitId = (String) auditInfo[0];
    String patientPartyId = (String) auditInfo[1];
    
    healthCareVaccineRepo.deleteById(vaccineId);
    auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, vaccineId);

    return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
}

//Favourite
	
	public ResponseEntity<Object> saveFavouriteVaccine(HealthCareVaccineAssignDTO dto) {
	    String favId = "";
	    String doctorPartyId = CurrentUserUtils.getPartyId();
	    Boolean isNewFav = false;
	    if (Utils.isEmpty(dto.getCvxCode()) && Utils.isEmpty(dto.getDescription())) {
            throw new GlobalException(ResponseMessage.NOT_FOUND, "Vaccine Code Cannot be empty.");
        }
	    
	    // Check duplicate
	    String excludeId = Utils.isEmpty(dto.getHealthCareVaccineAssignId()) ? "" : dto.getHealthCareVaccineAssignId();
	    boolean isDuplicate = healthCareVaccineAssignRepo.existsDuplicate(
	        doctorPartyId,
	        dto.getCvxCode(),
	        dto.getVaccineName(),
	        dto.getDescription(),
	        excludeId
	    );
	    if (isDuplicate) {
	        throw new GlobalException(ResponseMessage.FAVOURITE_ITEM_ALREADY_EXISTS, "This vaccine is already added as favorite.");
	    }
	    
	    if(Utils.isEmpty(dto.getHealthCareVaccineAssignId())) {
	    	if (!Utils.isEmpty(dto.getCvxCode()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) 
	    		throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
				
	    	favId = commonService.getNextSequenceValue("HEALTH_CARE_VACCINE_ASSIGN");
	    	isNewFav = true;
	    	dto.setHealthCareVaccineAssignId(favId);
	    }else if(!healthCareVaccineAssignRepo.existsById(dto.getHealthCareVaccineAssignId())) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Vaccine Assign Id not found.");
        }
	    else {
	    	favId = dto.getHealthCareVaccineAssignId();
	    }
	    HealthCareVaccineAssign favEntity = new HealthCareVaccineAssign();
	    favEntity.setHealthCareVaccineAssignId(favId);
	    favEntity.setDoctorPartyId(doctorPartyId);
	    favEntity.setCvxCode(dto.getCvxCode());
	    favEntity.setVaccineName(dto.getVaccineName());
	    favEntity.setDescription(dto.getDescription());
	    
	    healthCareVaccineAssignRepo.save(favEntity);
	   
	    if(isNewFav) {
	    	//Audit Log
	    	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
	    	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
	    	
	    	return  ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
	    } else {
	    	//Audit Log
	    	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
	    	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
	    	
	    	return  ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
	    }
	}

	public List<HealthCareVaccineAssignDTO> getFavouriteVaccines( String search , String labels) {
	    String role = CurrentUserUtils.getRole();
	    String partyId = CurrentUserUtils.getPartyId();
	    String parentPartyId = CurrentUserUtils.getGrandParentId();
	    List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role) ? List.of(partyId) : List.of(parentPartyId, partyId);
	    //List<HealthCareVaccineAssign> vaccines = healthCareVaccineAssignRepo.searchByDoctorAndKeyword(doctorPartyIds, search);
	    
	    if(Utils.isEmpty(labels)) {
	    	 List<Object[]> rows = healthCareVaccineAssignRepo.findVaccineFavouriteList(doctorPartyIds, search);

	 	    return rows.stream().map(row -> {
	 	        HealthCareVaccineAssignDTO dto = new HealthCareVaccineAssignDTO();
	 	        dto.setHealthCareVaccineAssignId(Objects.toString(row[0], null)); // ID as string
	 	        dto.setDoctorPartyId((String) row[1]);
	 	        dto.setCvxCode((String) row[2]);
	 	        dto.setVaccineName((String) row[3]);
	 	        dto.setDescription((String) row[4]);
	 	        String doctorId = (String) row[1];
	 	        dto.setDataFrom(
	 	            AppConstants.OWNER_ROLES.contains(role) ? null :
	 	            doctorId.equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE
	 	        );
	 	        return dto;
	 	    }).toList();
        }else {
        	 List<Object[]> rows = healthCareVaccineAssignRepo.findVaccineLabelsFavouriteList(doctorPartyIds,labels);

     	    return rows.stream().map(row -> {
     	        HealthCareVaccineAssignDTO dto = new HealthCareVaccineAssignDTO();
     	        dto.setHealthCareVaccineAssignId(Objects.toString(row[0], null)); // ID as string
     	        dto.setDoctorPartyId((String) row[1]);
     	        dto.setCvxCode((String) row[2]);
     	        dto.setVaccineName((String) row[3]);
     	        dto.setDescription((String) row[4]);
     	        String doctorId = (String) row[1];
     	        dto.setDataFrom(
     	            AppConstants.OWNER_ROLES.contains(role) ? null :
     	            doctorId.equals(parentPartyId) ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE
     	        );
     	        return dto;
     	    }).toList();
        }
	}

	 
	 @Transactional
	 public ResponseEntity<Object> deleteVaccineAssigns(HealthCareVaccineAssignDTO dto) {
	     if (Utils.isEmpty(dto.getHealthCareVaccineAssignIds())) {
	         throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Favorite Vaccine Assign IDs are missing");
	     }

	     List<HealthCareVaccineAssign> existingRecords = healthCareVaccineAssignRepo.findAllById(dto.getHealthCareVaccineAssignIds());

	     if (existingRecords.isEmpty()) {
	         throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No matching Favorite Vaccine Assign records found.");
	     }

	     Set<String> foundIds = existingRecords.stream().map(HealthCareVaccineAssign::getHealthCareVaccineAssignId).collect(Collectors.toSet());
	     List<String> invalidIds = dto.getHealthCareVaccineAssignIds().stream().filter(id -> !foundIds.contains(id)).toList();

	     healthCareVaccineAssignRepo.deleteAllById(foundIds);

	     Map<String, Object> response = new HashMap<>();
	     response.put("deletedFavoriteVaccineAssignIds", foundIds);
	     response.put("invalidFavoriteVaccineAssignIds", invalidIds);
	     
	   //Audit Log
	     String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	     auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);

	     return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	 }

	 
	 public Page<HealthCareVaccineDTO> getVaccinesByPartyId(String partyId,String visitId, String type, Pageable pageable) {
		    if (Utils.isEmpty(partyId)) 
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
		    else if (!patientRepository.existsById(partyId)) 
		        throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");		   

		    Page<HealthCareVaccine> vaccinePage;
		    if ("uncured".equalsIgnoreCase(type)) {
		        vaccinePage = healthCareVaccineRepo.findUncuredVaccine(partyId,visitId, pageable);
		    } else if ("cured".equalsIgnoreCase(type)) {
		        vaccinePage = healthCareVaccineRepo.findCuredVaccine(partyId,visitId, pageable);
		    } else {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid type");
		    }

		    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		    return vaccinePage.map(entity -> {
		        HealthCareVaccineDTO dto = new HealthCareVaccineDTO();
		        dto.setVaccineId(entity.getHealthCareVaccineId());
		        dto.setPatientPartyId(entity.getPartyId());
		        dto.setVisitId(entity.getHealthCareVisitId());
		        dto.setCvxCode(entity.getCvxCode());
		        
		        if (!Utils.isEmpty(entity.getDescription())) {
		            dto.setDescription(entity.getDescription());
		        } else if (!Utils.isEmpty(entity.getCvxCode())) {
		            dto.setDescription(healthCareVaccineRepo.findByCVXCode(entity.getCvxCode()));
		        } else {
		            dto.setDescription(null);
		        }

		        dto.setVaccineName(entity.getVaccineName());
		        dto.setDosage(entity.getDosage());
		        dto.setAdministrationRoute(entity.getAdministrationRoute());
		        dto.setManufactureDate(entity.getManufacturingDate() != null ? entity.getManufacturingDate().toString() : null);
		        dto.setExpiryDate(entity.getExpiryDate() != null ? entity.getExpiryDate().toString() : null);
		        dto.setNotes(entity.getNotes());
		        dto.setBatchNo(entity.getBatchNo());
		        dto.setDoctorPartyId(entity.getDoctorPartyId());
		        dto.setStatus(entity.getStatus());

		        if (entity.getVaccineDate() != null) {
		            dto.setVaccineDate(entity.getVaccineDate().format(formatter));
		            dto.setVaccinationSchedule("dateOfVaccine");
		        } else if (entity.getReminderDate() != null) {
		            dto.setVaccineDate(entity.getReminderDate().format(formatter));
		            dto.setVaccinationSchedule("nextDoseDate");
		        }

		        return dto;
		    });
		}
	 
	 public ResponseEntity<Object> updateOldVaccine1(String vaccineId) {
		 if(Utils.isEmpty(vaccineId)) {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Vaccine Id is Missing.");
		 }
		    Optional<HealthCareVaccine> existingData = healthCareVaccineRepo.findById(vaccineId);
		    if (!existingData.isPresent()) 
		        throw new GlobalException(ResponseMessage.NOT_FOUND, "Vaccine record not found.");

		    HealthCareVaccine vaccine = existingData.get();
		    if (!Utils.isEmpty(vaccine.getThruDate())) 
		        throw new GlobalException(ResponseMessage.UPDATE_FAILED, "Vaccine already marked as cured.");

		    vaccine.setThruDate(LocalDateTime.now());
		    healthCareVaccineRepo.save(vaccine);
	        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
		}
	 
	 public ResponseEntity<Object> updateOldVaccine(HealthCareVaccineDTO dto) {
	     String vaccineId = dto.getVaccineId();
	     String visitId = dto.getVisitId();

	     if (Utils.isEmpty(vaccineId)) 
	         throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Vaccine ID is missing.");
	         
	     if (Utils.isEmpty(visitId)) 
	          throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "visit ID is missing.");

	     HealthCareVaccine vaccine = healthCareVaccineRepo.findById(vaccineId)
	         .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "Vaccine record not found."));

	     if (!Utils.isEmpty(vaccine.getThruDate())) {
	         throw new GlobalException(ResponseMessage.UPDATE_FAILED, "Vaccine already marked as cured.");
	     }

	     vaccine.setThruDate(LocalDateTime.now());
	     healthCareVaccineRepo.save(vaccine);

	     String patientPartyId = vaccine.getPartyId();
 	     auditService.ehrAuditLog(MODULE_NAME, "Cured", visitId, patientPartyId, vaccineId);

	     return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
	 }

}

package com.health.medicalrecord.service;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.MailDetailsDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.service.SendMailAsync;
import com.health.medicalrecord.dto.HealthCareReferAssignDTO;
import com.health.medicalrecord.dto.HealthCareReferDTO;
import com.health.medicalrecord.repository.HealthCareReferAssignRepository;
import com.health.medicalrecord.repository.HealthCareReferRepository;
import com.health.model.entity.PartyRefer;
import com.health.model.entity.ReferAssign;
import com.health.patient.repository.PatientRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import com.health.common.repository.ModuleLabelRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class HealthCareReferService {

    private final HealthCareReferRepository healthCareReferRepo;
    private final HealthCareVisitService healthCareVisitService;
    private final PatientRepository patientRepository;
    private final HealthCareReferAssignRepository healthCareReferAssignRepo;
    private final CommonService commonService;
	private final HealthCareAuditService auditService;
    private final SendMailAsync sendMailAsync;
    private final PersonRepository personRepository;
    private final UserLoginRepository userLoginRepository;
    private final MedicalrecordLabelService medicalrecordLabelService;
    private final ModuleLabelRepository moduleLabelRepository;
    
    private static final String MODULE_NAME = "Referral";

    public ResponseEntity<Object> savePartyRefer(HealthCareReferDTO dto) {
    	dto.setReferedFromPartyId(CurrentUserUtils.getPartyId());
    	Boolean isNew = Utils.isEmpty(dto.getReferId()) ? true : false;
    	
    	if(isNew) {
            dto.setReferId(commonService.getNextSequenceValue("PARTY_REFER"));
    	}else {
    		return updateReferNotes(dto);
    	}	

        // Validate required fields
        if (Utils.isEmpty(dto.getPatientPartyId())) 
        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Party ID not be empty.");
        else if (!patientRepository.existsById(dto.getPatientPartyId())) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");

        if(Utils.isEmpty(dto.getEmail())) 
	        throw new GlobalException(ResponseMessage.INVALID_EMAIL_ID, "Email Id is missing.");
        else 
        	Utils.validateEmail(dto.getEmail());
        
//	    Utils.validPhoneNumber(dto.getPhone(), dto.getCountryCode());
        // Handle visitId
        String visitId = Utils.isEmpty(dto.getHealthCareVisitId())
                ? healthCareVisitService.createHealthRecord(dto.getPatientPartyId())
                : healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());
        
        dto.setHealthCareVisitId(visitId);
        
        // Check if already referred
        if(isNew){
        	healthCareReferRepo.findExistingRefer(dto.getPatientPartyId(), dto.getEmail() ,dto.getReferedFromPartyId())
   	 		.ifPresent(existing -> {
   	 			throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"This patient is already referred to this doctor.");
   	 		});
        }
         
        // Build entity
        PartyRefer partyRefer = new PartyRefer();
        partyRefer.setReferId(dto.getReferId());
        partyRefer.setPartyId(dto.getPatientPartyId());
        partyRefer.setReferredByPartyId(dto.getReferedFromPartyId());
        partyRefer.setReferredToPartyId(!Utils.isEmpty(dto.getReferredToPartyId()) ? dto.getReferredToPartyId() : null);
        partyRefer.setHealthCareVisitId(visitId);
        partyRefer.setName(dto.getName());
        partyRefer.setEmail(dto.getEmail());
        partyRefer.setPhone(dto.getPhone());
        partyRefer.setMobileCountryCode(dto.getMobileCountryCode());
        partyRefer.setCountryCode(dto.getCountryCode());
        partyRefer.setNotes(dto.getNotes());
        partyRefer.setFromTime(new Date());
        partyRefer.setUserFullName(CurrentUserUtils.getFullName());

        // Save
        healthCareReferRepo.save(partyRefer);
        sendReferDoctorMail(dto);
      
        if ("true".equalsIgnoreCase(dto.getAddFavourites())) {
        	HealthCareReferAssignDTO favDto = new HealthCareReferAssignDTO();
        	favDto.setDoctorPartyId(dto.getReferedFromPartyId());
        	favDto.setReferredToPartyId(!Utils.isEmpty(dto.getReferredToPartyId()) ? dto.getReferredToPartyId() : null);
            favDto.setName(dto.getName());
            favDto.setEmail(dto.getEmail());
            favDto.setPhone(dto.getPhone());
            favDto.setCountryCode(dto.getCountryCode());
            favDto.setMobileCountryCode(dto.getMobileCountryCode());
            favDto.setNotes(dto.getNotes());  
            
            saveReferAssign(favDto);
            
            List<String> labels = dto.getReferralLabels();
	        
            medicalrecordLabelService.saveLabels(favDto.getReferAssignId(), "REFER", labels);
        }
    
       auditService.ehrAuditLog(MODULE_NAME, "Create", visitId,dto.getPatientPartyId(), dto.getReferId());
       return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 

    }
    
    public ResponseEntity<Object> updateReferNotes(HealthCareReferDTO dto) {
        if (Utils.isEmpty(dto.getReferId())) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Refer ID is required.");
        }

        // Validate only notes can be updated
        if (!Utils.isEmpty(dto.getPatientPartyId()) ||
            !Utils.isEmpty(dto.getReferredToPartyId()) ||
            !Utils.isEmpty(dto.getHealthCareVisitId()) ||
            !Utils.isEmpty(dto.getPatientEmail()) ||
            !Utils.isEmpty(dto.getName()) ||
            !Utils.isEmpty(dto.getEmail()) ||
            !Utils.isEmpty(dto.getPhone()) ||
            !Utils.isEmpty(dto.getCountryCode()) ||
            !Utils.isEmpty(dto.getMobileCountryCode()) ||
            dto.getFromTime() != null || dto.getThruTime() != null) {
            
            throw new GlobalException(ResponseMessage.SAVE_FAILED, "Only 'notes' field is allowed to be updated.");
        }

        // Fetch the existing record
        PartyRefer existing = healthCareReferRepo.findById(dto.getReferId())
            .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "Refer record not found."));
        
        dto.setPatientPartyId(existing.getPartyId());
        dto.setReferedFromPartyId(existing.getReferredByPartyId());
        dto.setReferredToPartyId(existing.getReferredToPartyId());
        dto.setEmail(existing.getEmail());
        dto.setName(existing.getName());
        dto.setPhone(existing.getPhone());
        dto.setCountryCode(existing.getCountryCode());
        dto.setMobileCountryCode(existing.getMobileCountryCode());
        dto.setHealthCareVisitId(existing.getHealthCareVisitId());

        // Update only if notes have changed
        if (!Objects.equals(existing.getNotes(), dto.getNotes())) {
            existing.setNotes(dto.getNotes());
            healthCareReferRepo.save(existing);
            sendReferDoctorMail(dto);
        }
        
  
        // Handle Add to Favourites (use existing referral info)
        if ("true".equalsIgnoreCase(dto.getAddFavourites())) {
            HealthCareReferAssignDTO favDto = new HealthCareReferAssignDTO();
            favDto.setDoctorPartyId(existing.getReferredByPartyId());
            favDto.setReferredToPartyId(existing.getReferredToPartyId());
            favDto.setName(existing.getName());
            favDto.setEmail(existing.getEmail());
            favDto.setPhone(existing.getPhone());
            favDto.setCountryCode(existing.getCountryCode());
            favDto.setMobileCountryCode(existing.getMobileCountryCode());
            favDto.setNotes(existing.getNotes());

            saveReferAssign(favDto);
            
			List<String> labels = dto.getReferralLabels();
	        
            medicalrecordLabelService.saveLabels(favDto.getReferAssignId(), "REFER", labels);
        }
        
        auditService.ehrAuditLog(MODULE_NAME, "Update", dto.getHealthCareVisitId(),dto.getPatientPartyId(), dto.getReferId());
    	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
    }

    
    public List<HealthCareReferDTO> getReferByVisitId(String visitId) {
        if (Utils.isEmpty(visitId)) 
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"VisitId is missing or invalid.");
        
        
        List<PartyRefer> results = healthCareReferRepo.findByHealthCareVisitId(visitId);
        if (results.isEmpty()) 
            return Collections.emptyList();

        return results.stream().map(entity -> {
            HealthCareReferDTO dto = new HealthCareReferDTO();
           // Map<String, String> phoneNumberDetail = Utils.getPhoneNumberDetails(entity.getPhone(),entity.getCountryCode());
            
            dto.setReferId(entity.getReferId());
            dto.setPatientPartyId(entity.getPartyId());
            dto.setReferedFromPartyId(entity.getReferredByPartyId());
            dto.setReferredToPartyId(entity.getReferredToPartyId());
            dto.setHealthCareVisitId(entity.getHealthCareVisitId());
            dto.setName(entity.getName());
            dto.setEmail(entity.getEmail());
            if(entity.getCountryCode() == null || entity.getCountryCode().isEmpty()) {
            	Map <String, String> details =commonService.extractPhoneDetails(entity.getPhone(), entity.getMobileCountryCode());
            	dto.setPhone(details.get("phone"));
                dto.setMobileCountryCode(details.get("mobileCountryCode"));
			} else {
				dto.setPhone(entity.getPhone());
	            dto.setMobileCountryCode(entity.getMobileCountryCode());
			}
            dto.setCountryCode(entity.getCountryCode());
            dto.setNotes(entity.getNotes());
            dto.setCreatedStamp(entity.getCreatedStamp().toString());
            dto.setLastUpdatedStamp(entity.getLastUpdatedStamp().toString());
            dto.setUserFullName(entity.getUserFullName());
            Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getReferId(), "REFER");
            dto.setLabels(labLabels);
            return dto;
        }).collect(Collectors.toList());
    }

    public ResponseDTO<Object> deleteReferById(String referId) {
        if (Utils.isEmpty(referId)) 
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Refer ID is missing .");

        PartyRefer refer = healthCareReferRepo.findById(referId)
                .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "Reference not found with this ID: " + referId));

        healthCareReferRepo.delete(refer);
	    return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
    }
    
    public ResponseEntity<Object> saveReferAssign(HealthCareReferAssignDTO dto) {
        dto.setDoctorPartyId(CurrentUserUtils.getPartyId());
        Boolean isNewFav = false;

//        if (Utils.isEmpty(dto.getReferredToPartyId())) 
//            throw new GlobalException(ResponseMessage.NOT_FOUND, "Referred To Party ID must not be empty.");
        
        if(Utils.isEmpty(dto.getEmail())) 
	        throw new GlobalException(ResponseMessage.INVALID_EMAIL_ID, "Email Id is missing.");
        else 
        	Utils.validateEmail(dto.getEmail());
        
//	    Utils.validPhoneNumber(dto.getPhone(), dto.getCountryCode());

        	
        if(Utils.isEmpty(dto.getReferAssignId())) {
        	dto.setReferAssignId(commonService.getNextSequenceValue("REFER_ASSIGN"));
        	 boolean exists = healthCareReferAssignRepo.existsByEmailAndDoctorPartyId(dto.getEmail(), dto.getDoctorPartyId());
             if (exists)
                 throw new GlobalException(ResponseMessage.FAVOURITE_ITEM_ALREADY_EXISTS, "This email is already added as a favourite list.");
        	isNewFav = true;
        } else if(!healthCareReferAssignRepo.existsById(dto.getReferAssignId())){
            throw new GlobalException(ResponseMessage.NOT_FOUND, "No data found with this Id: " + dto.getReferAssignId());
        }
        
        ReferAssign referAssign = new ReferAssign();
        referAssign.setReferAssignId(dto.getReferAssignId());
        referAssign.setDoctorPartyId(dto.getDoctorPartyId());
        referAssign.setReferredToPartyId(dto.getReferredToPartyId());
        referAssign.setName(dto.getName());
        referAssign.setEmail(dto.getEmail());
        referAssign.setPhone(dto.getPhone());
        referAssign.setCountryCode(dto.getCountryCode());
        referAssign.setMobileCountryCode(dto.getMobileCountryCode());
        referAssign.setNotes(dto.getNotes());

        healthCareReferAssignRepo.save(referAssign);
        
        if(isNewFav) {
        	//Audit Log
        	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
        	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
        	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
        } else {
        	//Audit Log
        	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
        	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
        	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
        }

    }
    
    //Without pagination for EHR Module
    public List<HealthCareReferAssignDTO> getReferAssign(String search, String labels) {
    	String role = CurrentUserUtils.getRole();
	    String partyId = CurrentUserUtils.getPartyId();
	    String parentPartyId = CurrentUserUtils.getGrandParentId();

	    List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role)
	            ? List.of(partyId)
	            : List.of(parentPartyId, partyId);

       String sanitizeSearch = "";
        if (!Utils.isEmpty(search)) {
        	sanitizeSearch = search.replaceAll("[^a-zA-Z0-9@\\-_.]", "").toLowerCase().trim();
        }
        
        if(Utils.isEmpty(labels)) {
        	List<ReferAssign> entities = healthCareReferAssignRepo.searchReferAssignmentsByDoctorId(doctorPartyIds,sanitizeSearch);

            return entities.stream().map(entity -> {
                HealthCareReferAssignDTO dto = new HealthCareReferAssignDTO();
                dto.setReferAssignId(entity.getReferAssignId());
                dto.setDoctorPartyId(entity.getDoctorPartyId());
                dto.setReferredToPartyId(entity.getReferredToPartyId());
                dto.setName(entity.getName());
                dto.setEmail(entity.getEmail());
                if(entity.getCountryCode() == null || entity.getCountryCode().isEmpty()) {
                	Map <String, String> details =commonService.extractPhoneDetails(entity.getPhone(), entity.getMobileCountryCode());
                	dto.setPhone(details.get("phone"));
                    dto.setMobileCountryCode(details.get("mobileCountryCode"));
    			} else {
    				dto.setPhone(entity.getPhone());
    	            dto.setMobileCountryCode(entity.getMobileCountryCode());
    			}
                dto.setCountryCode(entity.getCountryCode()); 
                dto.setNotes(entity.getNotes());
                if (!AppConstants.OWNER_ROLES.contains(role)) {
                    String doctorPartyIdInRow = (entity.getDoctorParty() != null) ? entity.getDoctorParty().getPartyId() : null;
                    boolean isOwner = parentPartyId != null && parentPartyId.equals(doctorPartyIdInRow);
                    dto.setDataFrom(isOwner ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
                }
                return dto;
            }).collect(Collectors.toList());
        }else {
        	List<ReferAssign> entities = healthCareReferAssignRepo.searchReferAssignmentsLabelsByDoctorId(doctorPartyIds,labels);

            return entities.stream().map(entity -> {
                HealthCareReferAssignDTO dto = new HealthCareReferAssignDTO();
                dto.setReferAssignId(entity.getReferAssignId());
                dto.setDoctorPartyId(entity.getDoctorPartyId());
                dto.setReferredToPartyId(entity.getReferredToPartyId());
                dto.setName(entity.getName());
                dto.setEmail(entity.getEmail());
                if(entity.getCountryCode() == null || entity.getCountryCode().isEmpty()) {
                	Map <String, String> details =commonService.extractPhoneDetails(entity.getPhone(), entity.getMobileCountryCode());
                	dto.setPhone(details.get("phone"));
                    dto.setMobileCountryCode(details.get("mobileCountryCode"));
    			} else {
    				dto.setPhone(entity.getPhone());
    	            dto.setMobileCountryCode(entity.getMobileCountryCode());
    			}
                dto.setCountryCode(entity.getCountryCode()); 
                dto.setNotes(entity.getNotes());
                if (!AppConstants.OWNER_ROLES.contains(role)) {
                    String doctorPartyIdInRow = (entity.getDoctorParty() != null) ? entity.getDoctorParty().getPartyId() : null;
                    boolean isOwner = parentPartyId != null && parentPartyId.equals(doctorPartyIdInRow);
                    dto.setDataFrom(isOwner ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
                }
                return dto;
            }).collect(Collectors.toList());
        }

//        List<ReferAssign> entities = healthCareReferAssignRepo.searchReferAssignmentsByDoctorId(doctorPartyIds,sanitizeSearch,labels);
//
//        return entities.stream().map(entity -> {
//            HealthCareReferAssignDTO dto = new HealthCareReferAssignDTO();
//            dto.setReferAssignId(entity.getReferAssignId());
//            dto.setDoctorPartyId(entity.getDoctorPartyId());
//            dto.setReferredToPartyId(entity.getReferredToPartyId());
//            dto.setName(entity.getName());
//            dto.setEmail(entity.getEmail());
//            if(entity.getCountryCode() == null || entity.getCountryCode().isEmpty()) {
//            	Map <String, String> details =commonService.extractPhoneDetails(entity.getPhone(), entity.getMobileCountryCode());
//            	dto.setPhone(details.get("phone"));
//                dto.setMobileCountryCode(details.get("mobileCountryCode"));
//			} else {
//				dto.setPhone(entity.getPhone());
//	            dto.setMobileCountryCode(entity.getMobileCountryCode());
//			}
//            dto.setCountryCode(entity.getCountryCode()); 
//            dto.setNotes(entity.getNotes());
//            if (!AppConstants.OWNER_ROLES.contains(role)) {
//                String doctorPartyIdInRow = (entity.getDoctorParty() != null) ? entity.getDoctorParty().getPartyId() : null;
//                boolean isOwner = parentPartyId != null && parentPartyId.equals(doctorPartyIdInRow);
//                dto.setDataFrom(isOwner ? AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE);
//            }
//            return dto;
//        }).collect(Collectors.toList());
    }
    

    @Transactional
    public ResponseEntity<Object> deleteReferAssigns(HealthCareReferAssignDTO dto) {
        if (Utils.isEmpty(dto.getReferAssignIds())) 
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Refer Assign IDs are missing.");

        List<ReferAssign> existingRecords = healthCareReferAssignRepo.findAllById(dto.getReferAssignIds());

        if (existingRecords.isEmpty()) 
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No matching Refer Assign records found.");

        Set<String> foundIds = existingRecords.stream().map(ReferAssign::getReferAssignId).collect(Collectors.toSet());
        List<String> invalidIds = dto.getReferAssignIds().stream().filter(id -> !foundIds.contains(id)).toList();

        healthCareReferAssignRepo.deleteAllById(foundIds);

        Map<String, Object> response = new HashMap<>();
        response.put("deletedReferAssignIds", foundIds);
        response.put("invalidReferAssignIds", invalidIds);
        
      //Audit Log
        String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);

        return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
    }

    //Past History
    
    public Page<HealthCareReferDTO> getReferralHistoryByPartyId(String partyId,String visitId,String search,Pageable pageable) {
    	String sanitizeSearch =Utils.isEmpty(search) ? "" : search.replaceAll("[^a-zA-Z0-9@.\\-]", "").trim();

        if (Utils.isEmpty(partyId))
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Party ID is missing.");
        else if (!patientRepository.existsById(partyId)) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");

        Page<Object[]> referralsPage;
            referralsPage = healthCareReferRepo.findCompleteReferrals(partyId,visitId,sanitizeSearch, pageable);
     
            return referralsPage.map(obj -> {
                HealthCareReferDTO dto = new HealthCareReferDTO();
                dto.setReferId((String) obj[0]);
                dto.setPatientPartyId((String) obj[1]);
                dto.setReferedFromPartyId((String) obj[2]);
                dto.setReferredToPartyId((String) obj[3]);
                dto.setName((String) obj[4]);
                dto.setEmail((String) obj[5]);
                dto.setMobileCountryCode((String) obj[6]);
                dto.setCountryCode((String) obj[7]);
                dto.setPhone((String) obj[8]);
                dto.setNotes((String) obj[9]);
                dto.setHealthCareVisitId((String) obj[10]);
                dto.setFromTime(obj[11] != null ? (Date) obj[11] : null);
                dto.setThruTime(obj[12] != null ? (Date) obj[12] : null);
                return dto;
            });
    }
    
    public ResponseEntity<Object> updateReferralCompletion(HealthCareReferDTO dto) {
        String referId = dto.getReferId();
        String visitId = dto.getHealthCareVisitId();

        if (Utils.isEmpty(referId)) 
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Refer ID is missing.");

        PartyRefer referral = healthCareReferRepo.findById(referId)
            .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "No data found with this ID: " + referId));

        if (referral.getThruTime() != null) 
            throw new GlobalException(ResponseMessage.INVALID_INPUT, "Refer already completed.");

        referral.setThruTime(Utils.getSQLTimestamp());
        healthCareReferRepo.save(referral);

        String patientPartyId = referral.getPartyId();
        auditService.ehrAuditLog("Refer", "Completed", visitId, patientPartyId, referId);

        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    }
    
    //Ehr Refer Mail
    public void sendReferDoctorMail(HealthCareReferDTO dto) {
    	
        List<Object[]> getPatientName = personRepository.findPersonNameByPartyId(dto.getPatientPartyId());
    	List<Object[]> getReferrerDoctorName = personRepository.findPersonNameByPartyId(dto.getReferedFromPartyId());
    	//List<Object[]> getDoctorName = personRepository.findPersonNameByPartyId(dto.getReferredToPartyId());
    	
    	String patientEmailId = userLoginRepository.findOnlyUserLoginId(dto.getPatientPartyId());
    	String patientName = commonService.formatFullName(getPatientName.get(0));
    	String referredByDoctorName = commonService.formatFullName(getReferrerDoctorName.get(0));
    	String referredToDoctorName = dto.getName();

		MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
	    mailDetailsDTO.setToEmail(dto.getEmail());
	    mailDetailsDTO.setPartyIdTo(dto.getPatientPartyId());  //patient Party Id
	    mailDetailsDTO.setPatientName(patientName);
	    mailDetailsDTO.setDoctorName(referredToDoctorName);
	    mailDetailsDTO.setRefferName(referredByDoctorName);
	    mailDetailsDTO.setDescription(dto.getNotes());
	    mailDetailsDTO.setPatientEmail(patientEmailId);
		sendMailAsync.sendReferDoctorMailAsync(mailDetailsDTO);
		
		if(!Utils.isEmpty(patientEmailId)) 
			sendMailAsync.sendReferPatientMailAsync(mailDetailsDTO);
		
    }
    public void sendReferPatientMail(HealthCareReferDTO dto) {
    	
    }
}

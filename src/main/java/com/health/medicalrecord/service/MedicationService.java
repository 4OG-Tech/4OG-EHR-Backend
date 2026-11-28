package com.health.medicalrecord.service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareDrugAssignDTO;
import com.health.medicalrecord.dto.MedicationAssignQueryDTO;
import com.health.medicalrecord.dto.MedicationQueryDTO;
import com.health.medicalrecord.dto.MedicationRequestDTO;
import com.health.medicalrecord.dto.MedicationResponseDTO;
import com.health.model.entity.*;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

import com.health.medicalrecord.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import com.health.common.repository.ModuleLabelRepository;
@Service
@RequiredArgsConstructor
public class MedicationService {

	private final HealthCareDrugRepository healthCareDrugRepository;
	private final HealthCareDrugOrderRepository  healthCareDrugOrderRepository;
	
	@Autowired
	private final HealthCareDeliveryRepository healthCareDeliveryRepository;
	private final HealthCareDrugOrderTransactionRepository healthCareDrugOrderTransactionRepository;

    private final HealthCareDrugAssignRepository healthCareDrugAssignRepository;
    private final MedicalrecordLabelService medicalrecordLabelService;

	private final CommonService commonService;
	private final HealthCareVisitService healthCareVisitService;
    private final HealthCareAuditService auditService;
    private final ModuleLabelRepository moduleLabelRepository;

    private static final String MODULE_NAME = "Medication";


	 public List<MedicationQueryDTO> getMedicationDetailsByVisitId(String visitId) {
		    
	        //return healthCareDrugRepository.findMedicationDetailsByVisitId(visitId);
		// First get the medication details
		    List<MedicationQueryDTO> medications = healthCareDrugRepository.findMedicationDetailsByVisitId(visitId);
		    
		    return medications;
	 }
	 
	@Transactional
	public MedicationResponseDTO saveandUpdateMedication(MedicationRequestDTO medicationRequestDto) {

		String visitId = medicationRequestDto.getVisitId();
		boolean status = false;
		
		if (Utils.isEmpty(visitId)) {
			visitId = healthCareVisitService.createHealthRecord(medicationRequestDto.getPatientPartyId());
		}
		String drugOrderId = medicationRequestDto.getDrugOrderId(); // Save a new medication, always drugId empty.
		if (Utils.isEmpty(drugOrderId)) {
			// Check HEALTH_CARE_DELIVERY with status 'NEW'
			HealthCareDelivery existingDelivery = healthCareDeliveryRepository.findTopByHealthCareVisitIdAndStatus(visitId,
					"NEW");
			HealthCareDrugOrder healthCareDrugOrder;
			String deliveryStatus = (existingDelivery != null) ? existingDelivery.getStatus() : null;
			if (deliveryStatus == null) {
				drugOrderId = commonService.getNextSequenceValue("HEALTH_CARE_DRUG_ORDER");
				healthCareDrugOrder = new HealthCareDrugOrder();
				healthCareDrugOrder.setHealthCareDrugOrderId(drugOrderId);
				healthCareDrugOrder.setHealthCareVisit(visitReference(visitId));
				healthCareDrugOrder.setStatus("New");				
				healthCareDrugOrder.setFromDate(Utils.getSQLTimestamp());

				healthCareDrugOrderRepository.save(healthCareDrugOrder);
			} else {
				if (deliveryStatus.equalsIgnoreCase("SENT") || deliveryStatus.equalsIgnoreCase("RECEIVED")) {
					drugOrderId = commonService.getNextSequenceValue("HEALTH_CARE_DRUG_ORDER");
					healthCareDrugOrder = new HealthCareDrugOrder();
					healthCareDrugOrder.setHealthCareDrugOrderId(drugOrderId);
					healthCareDrugOrder.setHealthCareVisit(visitReference(visitId));
					healthCareDrugOrder.setStatus("New");
					healthCareDrugOrder.setFromDate(Utils.getSQLTimestamp());
					healthCareDrugOrderRepository.save(healthCareDrugOrder);
				}else {
					if (existingDelivery.getHealthCareDrugOrder() != null) {
						drugOrderId = existingDelivery.getHealthCareDrugOrder().getHealthCareDrugOrderId();
					}
				}
			}
		}
		MedicationResponseDTO response = new MedicationResponseDTO();
		Optional<HealthCareDrugOrder> drugOrderOpt = healthCareDrugOrderRepository.findById(drugOrderId);
		if (drugOrderOpt.isEmpty()) {
			 throw new GlobalException(ResponseMessage.NOT_FOUND);
		}
		HealthCareDrugOrder healthCareDrugOrder = drugOrderOpt.get();
		
		// Save Health Delivery record
		if (!drugOrderId.isEmpty()) {
			
			String healthCareDeliveryId = medicationRequestDto.getHealthcareDeliveryId();
			HealthCareDelivery healthCareDelivery;

			if (healthCareDeliveryId == null || healthCareDeliveryId.isEmpty()) {
			    healthCareDeliveryId = commonService.getNextSequenceValue("HEALTH_CARE_DELIVERY");
			    healthCareDelivery = new HealthCareDelivery();
			    healthCareDelivery.setId(healthCareDeliveryId);
			    healthCareDelivery.setStatus("New");
			} else {
			    Optional<HealthCareDelivery> existingDeliveryOpt = healthCareDeliveryRepository.findById(healthCareDeliveryId);
			    if (existingDeliveryOpt.isEmpty()) {
			    	 throw new GlobalException(ResponseMessage.NOT_FOUND);
			    }
			    healthCareDelivery = existingDeliveryOpt.get();
			}
			
			healthCareDelivery.setHealthCareVisitId(visitId);
			healthCareDelivery.setPatientId(medicationRequestDto.getPatientPartyId());
			healthCareDelivery.setHealthCareDrugOrder(healthCareDrugOrder);
			if(!Utils.isEmpty(medicationRequestDto.getStartDate())) {
				healthCareDelivery.setFromDate(Timestamp.valueOf(medicationRequestDto.getStartDate() + " 00:00:00"));
			}
			healthCareDeliveryRepository.save(healthCareDelivery);
			
			// Save Drug
			HealthCareDrug drug;
			String drugId = medicationRequestDto.getDrugId();
			if (!Utils.isEmpty(drugId)) {
				drug = healthCareDrugRepository.findById(drugId).orElse(null);
				if (drug == null) {
					 throw new GlobalException(ResponseMessage.NOT_FOUND);
				}
			} else {
				 if(!Utils.isEmpty(medicationRequestDto.getRxcui()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) {
					 throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
		        }
				drugId = commonService.getNextSequenceValue("HEALTH_CARE_DRUG_ID");
				drug = new HealthCareDrug();
				drug.setHealthCareDrugId(drugId);
				drug.setHealthCareDeliveryId(healthCareDeliveryId);
				status = true;
			}
			drug.setHealthCareDrugId(drugId);
			drug.setHealthCareDeliveryId(healthCareDeliveryId);
			drug.setRxNorm(medicationRequestDto.getRxcui());
			drug.setStrength(medicationRequestDto.getStrength());
			drug.setSigDirections(medicationRequestDto.getDirection());
			drug.setDispQuantity(BigDecimal.valueOf(medicationRequestDto.getQuantity()));
			drug.setRefills(BigDecimal.valueOf(medicationRequestDto.getRefills()));
			drug.setDaysSupplied(String.valueOf(medicationRequestDto.getDaySupply()));
			if (medicationRequestDto.getRxcui() != null && !medicationRequestDto.getRxcui().isEmpty()) {
			    drug.setDrugCode("RXNORM");
			} else {
			    drug.setDrugCode(null);
			}

			
			drug.setUserFullName(CurrentUserUtils.getFullName());
			
			String userType;
			String role = CurrentUserUtils.getRole();

			if (role.equals("HOSPITAL-OWNER") || role.equals("HOSPITAL") || role.equals("DOCTOR")) {
			    userType = "D";
			} else if (role.equals("HOSPITAL-USER")) {
			    userType = "U";
			} else {
			    userType = "O";
			}			
			drug.setUserType(userType);
			drug.setUpdatedTimestamp(Utils.getSQLTimestamp());

			if(CurrentUserUtils.getPlan().contains("ENTERPRISE")) {
				List<String> refillDates = new ArrayList<>();
			    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				
			    if(!Utils.isEmpty(medicationRequestDto.getStartDate())) {
			    	
			    	drug.setRefillsReminderDate1(null);
			        drug.setRefillsReminderDate2(null);
			        drug.setRefillsReminderDate3(null);
			        drug.setRefillsReminderDate4(null);
			        drug.setRefillsReminderDate5(null);

					LocalDate currentDate = LocalDate.parse(medicationRequestDto.getStartDate(), formatter);
				    
				    for (int j = 1; j <= medicationRequestDto.getRefills(); j++) {
				        refillDates.add(currentDate.format(formatter));
				        currentDate = currentDate.plusDays(medicationRequestDto.getDifferenceInDays() - 1);
				        
				        if(j == 1) {
				        	drug.setRefillsReminderDate1(currentDate);
				        }else if(j == 2) {
				        	drug.setRefillsReminderDate2(currentDate);
				        }else if(j == 3) {
				        	drug.setRefillsReminderDate3(currentDate);
				        }else if(j == 4) {
				        	drug.setRefillsReminderDate4(currentDate);
				        }else if(j == 5) {
				        	drug.setRefillsReminderDate5(currentDate);
				        }
				    }
				}
			    
			}

			drug.setShortDescription(medicationRequestDto.getDrugName());
			drug.setStartDate(medicationRequestDto.getStartDate());
			drug.setEndDate(medicationRequestDto.getEndDate());
			drug.setNotes(medicationRequestDto.getNotes());
			drug.setPrice(BigDecimal.valueOf(medicationRequestDto.getPrice()));
			healthCareDrugRepository.save(drug);
			
			healthCareVisitService.updateVisit(visitId);
			
			if(medicationRequestDto.isAddFavourites()) {
			    			    
			    boolean isDrugAssigned = healthCareDrugAssignRepository.existsByDoctorPartyIdAndRxNormAndShortDescription(
			            CurrentUserUtils.getPartyId(), 
			            medicationRequestDto.getRxcui(), 
			            medicationRequestDto.getDrugName());
			    
			    if(isDrugAssigned) {
			         throw new GlobalException(ResponseMessage.FAVOURITE_ITEM_ALREADY_EXISTS,"Medication already exists in favourites.");
			    }
			    
				 HealthCareDrugAssign healthCareDrugAssign  = new HealthCareDrugAssign();
				 String drugAssignId = commonService.getNextSequenceValue("HEALTH_CARE_DRUG_ASSIGN");
				 healthCareDrugAssign.setHealthCareDrugAssignId(drugAssignId);
				 healthCareDrugAssign.setDoctorPartyId(CurrentUserUtils.getPartyId());
				 healthCareDrugAssign.setShortDescription(medicationRequestDto.getDrugName());
				 healthCareDrugAssign.setRxNorm(medicationRequestDto.getRxcui());
				 healthCareDrugAssign.setStrength(medicationRequestDto.getStrength());
				 healthCareDrugAssign.setDirection(medicationRequestDto.getDirection());
				 healthCareDrugAssign.setQuantity(medicationRequestDto.getQuantity() != 0 ? BigDecimal.valueOf(medicationRequestDto.getQuantity()) : null);
				 healthCareDrugAssign.setRefills(medicationRequestDto.getRefills() != 0 ? BigDecimal.valueOf(medicationRequestDto.getRefills()) : null);
				 
				 if (!medicationRequestDto.getRxcui().isEmpty()) {
					 healthCareDrugAssign.setDrugCode("RXNORM");
					} else {
						healthCareDrugAssign.setDrugCode(null);
					}
				 healthCareDrugAssignRepository.save(healthCareDrugAssign);
				 List<String> labels = medicationRequestDto.getLabels();
			        
				 medicalrecordLabelService.saveLabels(healthCareDrugAssign.getHealthCareDrugAssignId(), "DRUG", labels);
			}
			
	        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, medicationRequestDto.getPatientPartyId(), drugId);

			// Build response
			response.setDrugId(drugId);
			response.setVisitId(visitId);
			response.setHealthcareDeliveryId(healthCareDeliveryId);
			response.setDrugOrderId(drugOrderId);
			response.setPatientPartyId(medicationRequestDto.getPatientPartyId());
			response.setRxcui(drug.getRxNorm());
			response.setDrugName(drug.getDrugName());
			response.setStrength(drug.getStrength());
			response.setDirection(drug.getSigDirections());
			response.setQuantity(medicationRequestDto.getQuantity());
			response.setRefills(medicationRequestDto.getRefills());
			response.setDaySupply(medicationRequestDto.getDaySupply());
			response.setStartDate(medicationRequestDto.getStartDate());
			response.setEndDate(medicationRequestDto.getEndDate());
			response.setNotes(medicationRequestDto.getNotes());
		}

		return response;
	}

	public HealthCareVisit visitReference(String visitId) {
		HealthCareVisit visit = new HealthCareVisit();
		visit.setHealthCareVisitId(visitId);
		return visit;
	}
	
	@Transactional
	public boolean deleteMedication(String healthCareDeliveryId, String drugId) {
	    
		Optional<HealthCareDelivery> optionalDelivery = healthCareDeliveryRepository.findById(healthCareDeliveryId);
	    
	    if (optionalDelivery.isEmpty()) {
	    	 throw new GlobalException(ResponseMessage.NOT_FOUND);
	    }

	    HealthCareDelivery delivery = optionalDelivery.get();
	    String healthCareDrugOrderId = delivery.getHealthCareDrugOrder().getHealthCareDrugOrderId();

	    if (healthCareDrugOrderId != null && !healthCareDrugOrderId.isEmpty()) {
	        
	    	// Delete from HEALTH_CARE_DRUG_ORDER_TRANSACTION by deliveryId
	        healthCareDrugOrderTransactionRepository.deleteByDeliveryId(healthCareDeliveryId);

	        // Check how many deliveries exist for the orderId
	        List<HealthCareDelivery> relatedDeliveries = healthCareDeliveryRepository.findAllByHealthCareDrugOrder_HealthCareDrugOrderId(healthCareDrugOrderId);
	        if (relatedDeliveries.size() == 1) {
	            // Delete the drug order only if it’s linked to just this delivery
	        	healthCareDrugOrderRepository.deleteById(healthCareDrugOrderId);
	        }
	        
	    }
	    
	    // Delete only from HEALTH_CARE_DELIVERY
        healthCareDeliveryRepository.deleteById(healthCareDeliveryId);
	    
	    if (drugId != null && !drugId.isEmpty()) {
	        healthCareDrugRepository.deleteById(drugId);
	    }
	    
        auditService.ehrAuditLog(MODULE_NAME, "Delete", delivery.getHealthCareVisitId(), delivery.getPatientId(), drugId);
	    
	    return true;
	}
	
	//Favourite
	
	@Transactional
	public ResponseEntity<Object> saveFavouriteMedication(HealthCareDrugAssignDTO dto) {
    	String assignId = "";
	    String doctorPartyId = CurrentUserUtils.getPartyId();
	    boolean isNew = Utils.isEmpty(dto.getHealthCareDrugAssignId());   
	    
	    if(!Utils.isEmpty(dto.getRxNorm()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) {
			 throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
        }
	    
	    if(Utils.isEmpty(dto.getRxNorm()) && Utils.isEmpty(dto.getShortDescription()))
	    {
	    	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Medication codes are required");
	    }
	    if (!Utils.isEmpty(dto.getRefills())) {
	        BigDecimal refills = dto.getRefills();
	        if (refills.compareTo(BigDecimal.ZERO) < 0 || refills.compareTo(new BigDecimal("5")) > 0) {
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Refills must be between 0 and 5.");
	        }
	    }

	    // Duplicate check
	    Optional<HealthCareDrugAssign> existing;
	    if (!Utils.isEmpty(dto.getRxNorm())) {
	        existing = healthCareDrugAssignRepository.findByDoctorPartyIdAndRxNorm(doctorPartyId, dto.getRxNorm());
	    } else {
	        existing = healthCareDrugAssignRepository.findByDoctorPartyIdAndShortDescription(doctorPartyId, dto.getShortDescription());
	    }

	    if (existing.isPresent() && (isNew || !existing.get().getHealthCareDrugAssignId().equals(dto.getHealthCareDrugAssignId()))) {
	        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Duplicate medication exists for this doctor.");
	    }

	    HealthCareDrugAssign entity = isNew ? new HealthCareDrugAssign() : 
	        healthCareDrugAssignRepository.findById(dto.getHealthCareDrugAssignId())
	            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Medication not found."));
	    
	    if (isNew) {
			assignId = commonService.getNextSequenceValue("HEALTH_CARE_DRUG_ASSIGN");
	        entity.setHealthCareDrugAssignId(assignId);
	        dto.setHealthCareDrugAssignId(assignId);
	    }

	    entity.setDoctorPartyId(doctorPartyId);
	    entity.setShortDescription(dto.getShortDescription());
	    entity.setRxNorm(dto.getRxNorm());
	    entity.setStrength(dto.getStrength());
	    entity.setQuantity(dto.getQuantity());
	    entity.setRefills(dto.getRefills());
	    entity.setDrugCode(dto.getDrugCode());
	    entity.setCompany(dto.getCompanyName());

	    healthCareDrugAssignRepository.save(entity);
	    
	    if(isNew) {
	    	//Audit Log
	    	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
	    	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
	    	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
	    } else {
	    	//Audit Log
	    	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
	    	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
	    	return  ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
	    }

	}

	
	public List<HealthCareDrugAssignDTO> getFavouriteMedications(String searchString , String labels) {
		String role = CurrentUserUtils.getRole();
		String partyId = CurrentUserUtils.getPartyId();
		String parentPartyId = CurrentUserUtils.getGrandParentId();
		List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role) ? List.of(partyId) : List.of(parentPartyId, partyId);	
		String searchPattern = searchString == null || searchString.isEmpty() ? "" : "%" + searchString + "%";
		
		if(Utils.isEmpty(labels)) {
			List<HealthCareDrugAssign> drugAssignList = healthCareDrugAssignRepository.findFavouriteMedications(doctorPartyIds, searchPattern);
	        
	        // If searchString is provided, filter the results further based on the searchString
	        if (searchString != null && !searchString.isEmpty()) {
	            drugAssignList = drugAssignList.stream()
	            		
	                    .filter(drug -> drug.getShortDescription().toLowerCase().contains(searchString.toLowerCase()) ||
	                                    drug.getRxNorm().toLowerCase().contains(searchString.toLowerCase()) ||
	                                    drug.getStrength().toLowerCase().contains(searchString.toLowerCase()) ||
	                                    drug.getDirection().toLowerCase().contains(searchString.toLowerCase()))
	                    .collect(Collectors.toList());
	        }
	        
	        return drugAssignList.stream()
	                .map(this::mapToDTO)
	                .collect(Collectors.toList());
        }else {
        	List<HealthCareDrugAssign> drugAssignList = healthCareDrugAssignRepository.findFavouriteLabelsMedications(doctorPartyIds, labels);
            return drugAssignList.stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());
        }
    }

	private HealthCareDrugAssignDTO mapToDTO(HealthCareDrugAssign healthCareDrugAssign) {
		String role = CurrentUserUtils.getRole();
		String parentPartyId = CurrentUserUtils.getGrandParentId();

        HealthCareDrugAssignDTO dto = new HealthCareDrugAssignDTO();
        dto.setHealthCareDrugAssignId(healthCareDrugAssign.getHealthCareDrugAssignId());
        dto.setDoctorPartyId(healthCareDrugAssign.getDoctorPartyId());
        dto.setShortDescription(healthCareDrugAssign.getShortDescription());
        dto.setRxNorm(healthCareDrugAssign.getRxNorm());
        dto.setStrength(healthCareDrugAssign.getStrength());
        dto.setQuantity(healthCareDrugAssign.getQuantity());
        dto.setRefills(healthCareDrugAssign.getRefills());
        dto.setDrugCode(healthCareDrugAssign.getDrugCode());
        dto.setCompanyName(healthCareDrugAssign.getCompany());
        if (!AppConstants.OWNER_ROLES.contains(role)) {
            dto.setDataFrom(healthCareDrugAssign.getDoctorPartyId().equals(parentPartyId)
                    ? AppConstants.OWNER_ROLE
                    : AppConstants.DOCTOR_ROLE);
        }

        return dto;
    }
	
	@Transactional
	public ResponseEntity<Object> deleteFavouriteMedications(List<String> ids) {
	    if (Utils.isEmpty(ids)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"No Favourite Medication IDs provided for deletion.");
	    }
	    List<String> deletedIds = new ArrayList<>();
	    List<String> invalidIds = new ArrayList<>();
	    for (String id : ids) {
	        if (healthCareDrugAssignRepository.existsById(id)) {
	            healthCareDrugAssignRepository.deleteById(id);
	            deletedIds.add(id);
	        } else {
	            invalidIds.add(id);
	        }
	    }
	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedIds", deletedIds);
	    response.put("invalidIds", invalidIds);
	    
	  //Audit Log
	    String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(deletedIds.size() > 1 ? "s" : "")+" deleted.";
	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);
	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}

	//History
    public Page<MedicationAssignQueryDTO> getPastMedications(String patientPartyId,String visitId, String type, Pageable pageable) {
    	 if (patientPartyId == null || patientPartyId.isEmpty()) {
         	throw new GlobalException(ResponseMessage.NOT_FOUND);
         }
    	 
    	 type = (type == null || type.trim().isEmpty()) ? "Inprogress" : type.trim();
    	 
    	  if (visitId == null || visitId.trim().isEmpty()) {
    	      visitId = null;
          }
          
        return healthCareDrugRepository.getPastMedications(patientPartyId,visitId, type, pageable);
    }

	  @Transactional
	  public ResponseEntity<Object> endMedications(String drugId) {
	      if (Utils.isEmpty(drugId)) 
	          throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Drug ID is missing.");
	   
	      HealthCareDrug drug = healthCareDrugRepository.findById(drugId)
	              .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "Drug not found."));
	      
	      drug.setThruDate(LocalDateTime.now()); 
	      healthCareDrugRepository.save(drug);
	      
	     Optional<HealthCareDelivery> optionalDelivery = healthCareDeliveryRepository.findById(drug.getHealthCareDeliveryId());
	      if (optionalDelivery.isPresent()) {
	          HealthCareDelivery delivery = optionalDelivery.get();
	          auditService.ehrAuditLog(MODULE_NAME,"Ended", delivery.getHealthCareVisitId(), delivery.getPatientId(), drugId);
	      }
	      
	      return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
	  }
	    
}
package com.health.pharmacyorder.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.repository.AuxiliaryUserLoginRepository;
import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.PharmacyDTO;
import com.health.medicalrecord.dto.PharmacyOrderRequestAdminDTO;
import com.health.medicalrecord.dto.PharmacyOrderSentDTO;
import com.health.medicalrecord.repository.HealthCareDeliveryRepository;
import com.health.medicalrecord.repository.HealthCareDrugOrderRepository;
import com.health.medicalrecord.repository.HealthCareDrugOrderTransactionRepository;
import com.health.medicalrecord.repository.HealthCareDrugRepository;
import com.health.medicalrecord.repository.PharmacyRepository;
import com.health.messages.dto.SendMessageDTO;
import com.health.messages.service.MessagesService;
import com.health.model.entity.HealthCareDelivery;
import com.health.model.entity.HealthCareDrugOrder;
import com.health.model.entity.HealthCareDrugOrderTransaction;
import com.health.model.entity.HealthCareVisit;
import com.health.pharmacyorder.dto.HealthCareDrugDTO;
import com.health.pharmacyorder.dto.PharmacyDispatchRequestDTO;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PharmacyOrderService {
    
    private final HealthCareDeliveryRepository healthCareDeliveryRepository;
    private final HealthCareDrugRepository healthCareDrugRepository;
    
    private final PersonRepository personRepository;
    private final PharmacyRepository pharmacyRepository;
    private final HealthCareDeliveryRepository deliveryRepository;
    private final HealthCareDrugOrderRepository drugOrderRepository;
    private final HealthCareDrugOrderTransactionRepository transactionRepo;
    private final HealthCareVisitRepository healthCareVisitRepository;
    private final AuxiliaryUserLoginRepository auxiliaryUserLoginRepository;
    private final MessagesService messagesService;
    
    private static final String RECEIVED = "Received";
    
    private final CommonService commonService;
   
    public Page<HealthCareDrugDTO> getPendingDispatchedDrugs(String orderId, String selectedStatus, Pageable pageable) {
        List<HealthCareDelivery> deliveries = healthCareDeliveryRepository.findByHealthCareDrugOrder_HealthCareDrugOrderId(orderId);

        List<HealthCareDrugDTO> filteredDrugs = deliveries.stream()
                .filter(delivery -> {
                    String status = delivery.getStatus();
                    return ("pending".equalsIgnoreCase(selectedStatus) && !"received".equalsIgnoreCase(status)) ||
                           ("dispatched".equalsIgnoreCase(selectedStatus) && "received".equalsIgnoreCase(status));
                })
                .flatMap(delivery -> {
                    List<HealthCareDrugDTO> drugs = healthCareDrugRepository.findSelectedFieldsByDeliveryId(delivery.getId());
                    return drugs != null ? drugs.stream() : Stream.empty();
                })
                .toList();

        int total = filteredDrugs.size();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), total);

        List<HealthCareDrugDTO> pagedDrugs = start <= end ? filteredDrugs.subList(start, end) : List.of();

        return new PageImpl<>(pagedDrugs, pageable, total);
    }
    
    public List<PharmacyDTO> getPharmacies() {
        String parentPartyId = CurrentUserUtils.getPartyId();
        return pharmacyRepository.findPharmaciesByParentPartyId(parentPartyId);
    }
    
    public ResponseEntity<Object> sendPharmacyOrder(PharmacyOrderSentDTO request) {

        if( Utils.isEmpty(request.getVisitId())) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit Id is missing");
        }   
        
        List<String> orderIds = deliveryRepository.findDrugOrderIdsByVisitId(request.getVisitId());

        if (orderIds.isEmpty()) {
            throw new GlobalException(ResponseMessage.NOT_FOUND, "There are no new medications that need to be sent to the pharmacy.");
        }

        deliveryRepository.updateDeliveryStatusAndAssignee(request.getVisitId(), request.getPharmacyEmail());
        drugOrderRepository.updateDrugOrderStatusToSent(orderIds);

        Optional<HealthCareVisit> healthCareVisit = healthCareVisitRepository.findById(request.getVisitId());
        if (healthCareVisit.isPresent()) {
            HealthCareVisit visit = healthCareVisit.get();
            
            List<Object[]> getPatientName = personRepository.findPersonNameByPartyId(visit.getPatientId());
            String patientName  = getPatientName.isEmpty() ? null : getPatientName.get(0)[0].toString() + " " + getPatientName.get(0)[1].toString();
            String pharmacistPartyId = auxiliaryUserLoginRepository.findFirstPartyIdByUserLoginId(request.getPharmacyEmail());
              
            SendMessageDTO messageDto = new SendMessageDTO();
            messageDto.setPartyIdFrom(visit.getDoctorPartyId());
            messageDto.setPartyIdTo(pharmacistPartyId);
            messageDto.setSubject("Prescription Details");
            messageDto.setMessage("<span>Attention! Medication prescribed for "+patientName+". </span>");
            messagesService.saveMessage(messageDto);
        }
        
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.PHARMACY_ORDER_SENT));
    }
    
    public Map<String, Object> updatePharmacyDispatch(PharmacyDispatchRequestDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
        	List<Long> deliveryIds = dto.getDeliveryIds();

            for (Long deliveryId : deliveryIds) {
                Optional<HealthCareDelivery> optionalDelivery = deliveryRepository.findById(String.valueOf(deliveryId));
                if (optionalDelivery.isPresent()) {
                    HealthCareDelivery delivery = optionalDelivery.get();
                    delivery.setStatus(RECEIVED);
                    delivery.setThruDate(Utils.getSQLTimestamp());
                    deliveryRepository.save(delivery);

                    boolean exists = transactionRepo.existsById(deliveryId.toString()); // Adjust logic if necessary
                    if (!exists) {
                        HealthCareDrugOrderTransaction txn = new HealthCareDrugOrderTransaction();
                        String drugOrderId = commonService.getNextSequenceValue("HEALTH_CARE_DRUG_ORDER_TRANSACTION");
                        txn.setHealthCareDrugOrderTransactionsId(drugOrderId);
                        txn.setHealthCareDeliveryId(String.valueOf(deliveryId));
                        
                        Optional<HealthCareDrugOrder> orderOpt = drugOrderRepository.findById(dto.getOrderId());
                        if (orderOpt.isPresent()) {
                            txn.setHealthCareDrugOrder(orderOpt.get());
                        } else {
                            throw new IllegalArgumentException("Order not found with ID: " + dto.getOrderId());
                        }
                        txn.setAmount(dto.getAmount());
                        txn.setTransactionDate(Utils.getSQLTimestamp());
                        transactionRepo.save(txn);
                    }
                }
            }

            // Fetch all deliveries for the order
            List<HealthCareDelivery> deliveries = deliveryRepository.findAll().stream()
                    .filter(d -> dto.getOrderId().equals(
                        d.getHealthCareDrugOrder() != null ? d.getHealthCareDrugOrder().getHealthCareDrugOrderId() : null
                    )).toList();


            boolean allReceived = deliveries.stream().allMatch(d -> RECEIVED.equalsIgnoreCase(d.getStatus()));
            boolean anyReceived = deliveries.stream().anyMatch(d -> RECEIVED.equalsIgnoreCase(d.getStatus()));

            Optional<HealthCareDrugOrder> optionalOrder = drugOrderRepository.findById(dto.getOrderId());
            if (optionalOrder.isPresent()) {
                HealthCareDrugOrder order = optionalOrder.get();
                if (allReceived) {
                    order.setStatus("Completed");
                } else if (anyReceived) {
                    order.setStatus("Partially completed");
                }
                order.setThruDate(Utils.getSQLTimestamp());
                drugOrderRepository.save(order);
            }

            result.put("status", true);
        } catch (Exception e) {
            result.put("status", false);
            result.put("errmsg", e.getMessage());
        }

        return result;
    }
        
    public Page<PharmacyOrderRequestAdminDTO> getDrugOrdersByAdmin(
    		String search, String status,  String dateFilter, Date fromDate, Date toDate, Pageable pageable) {
	    String role = CurrentUserUtils.getRole();
	    boolean useThruDate = false;
	    List<String> assigneeIds;
	    if (AppConstants.OWNER_ROLES.contains(role)) {
	        String partyIdFrom = CurrentUserUtils.getPartyId();
	        assigneeIds = deliveryRepository.findAssigneeIdsByPharmacyUser(partyIdFrom);
	        status = "Completed";
	        useThruDate = true;
	    } else if (AppConstants.PHARMACY_ROLE.equals(role)) {
	        String userLoginId = CurrentUserUtils.getUserLoginId();
	        assigneeIds = List.of(userLoginId);
	    } else {
	        throw new IllegalArgumentException("Unsupported role: " + role);
	    }
	    if (Utils.isEmpty(assigneeIds)) {
	        return Page.empty(pageable);
	    }	 
	    String wildcardSearch = (search != null && !search.trim().isEmpty()) ? "%" + search.trim().toLowerCase() + "%"  : null;
	    String statusFilter = mapPharmacyOrderStatus(status); 
	    Page<PharmacyOrderRequestAdminDTO> result =  drugOrderRepository.getDrugOrdersByPharmacyAdmin(assigneeIds, statusFilter,wildcardSearch,
	    		                                      dateFilter,fromDate,toDate,    useThruDate,pageable);
	    String dateFormat = CurrentUserUtils.getDateFormat();
	    List<PharmacyOrderRequestAdminDTO> pharmacyOrderList = result.stream()
	            .map(dto -> {
	              
	                if(!Utils.isEmpty(dto.getFromDate()))
	                	dto.setFromDate(Utils.convertDateToUserFormat(dto.getFromDate(), dateFormat, String.class));

	                if(!Utils.isEmpty(dto.getThruDate()))
	                	dto.setThruDate(Utils.convertDateToUserFormat(dto.getThruDate(), dateFormat, String.class));

	                if(!Utils.isEmpty(dto.getStatus())) {
	                	dto.setStatus(dto.getStatus().equalsIgnoreCase("sent") ? "new" : dto.getStatus().toLowerCase());
	                }
	                	
	                return dto;
	            }).toList();
        return new PageImpl<>(pharmacyOrderList, pageable, result.getTotalElements());
	}
    

	private String mapPharmacyOrderStatus(String rawStatus) {
	    if (Utils.isEmpty(rawStatus)) return null;
	    return switch (rawStatus.toLowerCase()) {
	        case "new" -> "Sent";
	        case "partially-completed" -> "Partially Completed";
	        case "completed" -> "Completed";
	        default -> rawStatus;
	    };
	}


}

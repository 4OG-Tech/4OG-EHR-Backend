package com.health.patient.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.model.entity.HospitalBed;
import com.health.model.entity.InpatientAdmission;
import com.health.model.entity.InpatientAdmission.AdmissionStatus;
import com.health.model.entity.InpatientAdmission.AdmissionType;
import com.health.model.entity.Patient;
import com.health.patient.dto.InpatientDTO;
import com.health.billing.repository.InvoiceItemRepository;
import com.health.billing.repository.InvoiceRepository;
import com.health.billing.repository.PaymentApplicationRepository;
import com.health.billing.service.InvoiceService;
import com.health.billing.service.PaymentService;
import com.health.patient.repository.InpatientAdmissionRepository;
import com.health.patient.repository.InpatientAdmissionTrackRepository;
import com.health.patient.repository.InpatientInvoiceTrackRepository;
import com.health.patient.repository.PatientRepository;
import com.health.settings.repository.HospitalBedRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InpatientService {

	private final InpatientAdmissionRepository inpatientAdmissionRepository;
	private final PatientRepository patientRepository;
	private final HospitalBedRepository hospitalBedRepository;
	private final InpatientAdmissionTrackRepository inpatientAdmissionTrackRepository;
	private final InvoiceRepository invoiceRepository;
	private final InvoiceItemRepository invoiceItemRepository;
	private final PaymentApplicationRepository paymentApplicationRepository;
	private final InpatientInvoiceTrackRepository inpatientInvoiceTrackRepository;

	private final CommonService commonService;

	@Autowired
	@Lazy
	private PaymentService paymentService;

	@Autowired
	@Lazy
	private InvoiceService invoiceService;
	
	public Page<InpatientDTO> getListInpatient(String search, String admissionType, String status, Pageable pageable) {
		if (!Utils.isEmpty(search)) {
			search = search.replace("-", "");
		}
		Page<Object[]> results = inpatientAdmissionRepository.findInpatientListByPartyId(
			CurrentUserUtils.getGrandParentId(), search, admissionType, status, pageable);
		return results.map(this::mapToInpatientDTO);
	}

	private InpatientDTO mapToInpatientDTO(Object[] row) {
		InpatientDTO dto = new InpatientDTO();
		dto.setPatientName(Utils.getString(row[0]));
		dto.setAdmissionId(Utils.getString(row[1]));
		dto.setPartyId(Utils.getString(row[2]));
		dto.setInvoiceId(Utils.getString(row[3]));
		dto.setAdmissionDate(Utils.getString(row[4]));
		dto.setDischargeDate(Utils.getString(row[5]));
		dto.setAdmissionType(Utils.getString(row[6]));
		dto.setBedId(Utils.getString(row[7]));
		dto.setBedNo(Utils.getString(row[8]));
		dto.setRoomId(Utils.getString(row[9]));
		dto.setRoomNo(Utils.getString(row[10]));
		dto.setDischargeSummary(Utils.getString(row[11]));
		dto.setStatus(Utils.getString(row[12]));
		dto.setHasAtLeastOneInvoice(
		    row[13] != null && (
		        row[13] instanceof Boolean b && b ||
		        row[13] instanceof Number n && n.intValue() == 1 ||
		        row[13] instanceof String s && "1".equals(s)
		    )
		);
		return dto;
	}

	@Transactional
	public ResponseDTO<Object> assignRoom(InpatientDTO request) {
		boolean isEdit = false;
		if(!Utils.isEmpty(request.getAdmissionId())) {
			isEdit = true;
		}
		
		validateRequest(request, isEdit);

		String organizationId = CurrentUserUtils.getGrandParentId();
		String patientId = request.getPartyId();

		// Check patient type
		String patientType = patientRepository.findPatientTypeByPartyId(patientId);
		if (Utils.isEmpty(patientType)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient type not found");
		}

		// Validate bed availability for the organization
		boolean isBedAvailable = inpatientAdmissionRepository.isBedAvailableForOrganization(
			organizationId, request.getRoomId(), request.getBedId());

		if (!isBedAvailable) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
				"The selected room bed is not available.");
		}

		// Parse admission type
		AdmissionType admissionType = null;
		if(!isEdit) {
			admissionType = parseAdmissionType(request.getAdmissionType());
		}

		if (Utils.isEmpty(request.getAdmissionId())) {
			createNewAdmission(patientId, request, admissionType, patientType);
			return ResponseDTO.success(null, ResponseMessage.SAVE_SUCCESS);
		} else {
			updateExistingAdmission(request, patientId);
			return ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS);
		}
	}

	private void validateRequest(InpatientDTO request, boolean isEdit) {
		if (Utils.isEmpty(request.getRoomId()) || Utils.isEmpty(request.getBedId()) ||
			Utils.isEmpty(request.getPartyId())) {
			if(Utils.isEmpty(request.getAdmissionType()) && !isEdit) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Room assignment failed - missing required fields");
			}
		}
	}

	private AdmissionType parseAdmissionType(String admissionTypeStr) {
		if (Utils.isEmpty(admissionTypeStr)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Admission type is required");
		}

		try {
			return AdmissionType.valueOf(admissionTypeStr);
		} catch (IllegalArgumentException e) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid admission type: " + admissionTypeStr);
		}
	}

	private void createNewAdmission(String patientId, InpatientDTO request,
			AdmissionType admissionType, String patientType) {

		// Check if patient is already admitted
		if ("IN".equals(patientType)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient is already admitted");
		}

		// Update bed status to occupied
		HospitalBed bed = hospitalBedRepository.findByBedId(request.getBedId())
			.orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Bed not found"));

		Patient patient = patientRepository.findByPartyId(patientId)
			.orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Patient not found"));

		bed.setOccupiedBy(patient);
		bed.setBedStatus(HospitalBed.BedStatus.OCCUPIED);
		hospitalBedRepository.save(bed);

		// Generate admission ID and create admission record
		String admissionId = commonService.getNextSequenceValue("INPATIENT_ADMISSION_ID");

		InpatientAdmission admission = new InpatientAdmission();
		admission.setAdmissionId(admissionId);
		admission.setPatient(patient);
		admission.setHospitalBed(bed);
		admission.setAdmissionType(admissionType);
		admission.setStatus(AdmissionStatus.ADMITTED);
		admission.setAdmissionDate(Utils.isEmpty(request.getAdmissionDate()) ? new Date() : Utils.convertDateToSQLDateFormat(request.getAdmissionDate(), CurrentUserUtils.getDateFormat(), Date.class));
		admission.setCreatedTimestamp(new Date());
		admission.setUpdatedTimestamp(new Date());
		inpatientAdmissionRepository.save(admission);

		// Update patient type to IN
		patient.setPatientType("IN");
		patientRepository.save(patient);
	}

	private void updateExistingAdmission(InpatientDTO request, String patientId) {

		InpatientAdmission admission = inpatientAdmissionRepository.findByAdmissionId(request.getAdmissionId())
			.orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Admission not found"));

		String currentBedId = admission.getHospitalBed() != null ? admission.getHospitalBed().getBedId() : null;

		// If bed has changed, update bed statuses
		if (!request.getBedId().equals(currentBedId)) {
			// Release old bed
			if (currentBedId != null) {
				hospitalBedRepository.updateBedAsAvailable(currentBedId);
			}

			// Occupy new bed
			HospitalBed newBed = hospitalBedRepository.findByBedId(request.getBedId())
				.orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Bed not found"));

			Patient patient = patientRepository.findByPartyId(patientId)
				.orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Patient not found"));

			newBed.setOccupiedBy(patient);
			newBed.setBedStatus(HospitalBed.BedStatus.OCCUPIED);
			hospitalBedRepository.save(newBed);

			admission.setHospitalBed(newBed);
		}

		// Update admission details
		if (request.getAdmissionDate() != null) {
			admission.setAdmissionDate(Utils.isEmpty(request.getAdmissionDate()) ? new Date() : Utils.convertDateToSQLDateFormat(request.getAdmissionDate(), CurrentUserUtils.getDateFormat(), Date.class));
		}
		admission.setUpdatedTimestamp(new Date());

		inpatientAdmissionRepository.save(admission);

		// Update track record if exists
		if (inpatientAdmissionRepository.existsTrackByAdmissionId(request.getAdmissionId())) {
			List<Object[]> roomBedInfo = hospitalBedRepository.findBedAndRoomNoByIds(
				request.getRoomId(), request.getBedId());

			if (!roomBedInfo.isEmpty()) {
				Object[] info = roomBedInfo.get(0);
				String bedNo = info[0] != null ? info[0].toString() : "";
				String roomNo = info[1] != null ? info[1].toString() : "";

				inpatientAdmissionTrackRepository.updateRoomAndBedNo(
					request.getAdmissionId(), roomNo, bedNo);
			}
		}
	}

	@Transactional
	public ResponseDTO<Object> dischargePatient(InpatientDTO request) {
		String admissionId = request.getAdmissionId();
		String dischargeSummary = request.getDischargeSummary();

		// Validate required fields
		if (Utils.isEmpty(admissionId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Admission ID is required.");
		}

		InpatientAdmission admission = inpatientAdmissionRepository.findById(admissionId)
			.orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Admission not found."));

		hospitalBedRepository.updateBedAsAvailable(admission.getHospitalBed().getBedId());

		Patient patient = patientRepository.findByPartyId(admission.getPatient().getPartyId())
			.orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Patient not found"));
		patient.setPatientType("OLD_IN");
		patientRepository.save(patient);

		if (!Utils.isEmpty(dischargeSummary)) {
			admission.setDischargeSummary(dischargeSummary);
		}
		admission.setStatus(AdmissionStatus.DISCHARGED);
		admission.setDischargeDate(Utils.isEmpty(request.getDischargeDate()) ? new Date() : Utils.convertDateToSQLDateFormat(request.getDischargeDate(), CurrentUserUtils.getDateFormat(), Date.class));
		admission.setUpdatedTimestamp(new Date());
		inpatientAdmissionRepository.save(admission);

		if(!Utils.isEmpty(admission.getInvoiceId())) {
			String finalizeBill = invoiceRepository.findFinalizeBillByInvoiceId(admission.getInvoiceId());
			if (Utils.isEmpty(finalizeBill) || "0".equals(finalizeBill)) {
				int updated = invoiceRepository.updateFinalizeBill(admission.getInvoiceId(), "1");
				if (updated <= 0) {
					throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Failed to finalize invoice");
				}
			}
		}

		return ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS);
	}
	
	public ResponseEntity<Object> getPatientInvoiceInfo(String patientPartyId) {

	    boolean shouldAddRoomRent = false;
	    String invoiceId = null;
	    String patientType = "OUT"; // default

	    // 1. Validate input
	    if (!Utils.isEmpty(patientPartyId)) {

	        // Fetch patient type
	        String dbPatientType = patientRepository.findPatientTypeByPartyId(patientPartyId);

	        if (!Utils.isEmpty(dbPatientType)) {
	            patientType = dbPatientType;

	            // 2. Only for IN / OLD_IN
	            if ("IN".equals(patientType) || "OLD_IN".equals(patientType)) {
	                List<Object[]> result = inpatientAdmissionRepository.getPatientInvoiceInfo(patientPartyId);

	                if (!Utils.isEmpty(result)) {
	                    Object[] row = result.get(0);

	                    String status = row[1] != null ? row[1].toString() : null;
	                    invoiceId = row[2] != null ? row[2].toString() : null;

	                    // Room rent logic
	                    if ("IN".equals(patientType) && AdmissionStatus.ADMITTED.toString().equals(status)) {
	                        shouldAddRoomRent = true;
	                    }
	                }
	            }
	        }
	    }

	    // 3. ALWAYS return these 3 keys
	    Map<String, Object> finalResponse = new HashMap<>();
	    finalResponse.put("shouldAddRoomRent", shouldAddRoomRent);
	    finalResponse.put("invoiceId", invoiceId);
	    finalResponse.put("patientType", patientType);

	    return ResponseEntity.ok(finalResponse);
	}

	public Map<String, Object> getPatientRoomDetails(String patientPartyId) {
	    Map<String, Object> result = new HashMap<>();
	    Map<String, Object> roomDetails = new HashMap<>();
	    String patientType = "OUT"; // default

	    if (!Utils.isEmpty(patientPartyId)) {
	        String dbPatientType = patientRepository.findPatientTypeByPartyId(patientPartyId);

	        if (!Utils.isEmpty(dbPatientType)) {
	            patientType = dbPatientType;

	            if ("IN".equals(patientType)) {
	                List<Object[]> roomData = inpatientAdmissionRepository.findRoomDetailsByPatientId(patientPartyId);

	                if (!Utils.isEmpty(roomData)) {
	                    Object[] row = roomData.get(0);

	                    roomDetails.put("ROOM_NO", row[0]);
	                    roomDetails.put("ROOM_PRICE", row[1]);
	                    roomDetails.put("BED_NO", row[2]);
	                    roomDetails.put("ADMISSION_DATE", row[3]);
	                    roomDetails.put("STATUS", row[4]);
	                    roomDetails.put("DISCHARGE_SUMMARY", row[5]);

	                    // Calculate number of days
	                    if (row[3] != null) {
	                        Date admissionDate = (Date) row[3];
	                        LocalDateTime admissionDateTime = admissionDate.toInstant()
	                            .atZone(ZoneId.systemDefault())
	                            .toLocalDateTime();
	                        LocalDateTime currentDateTime = LocalDateTime.now();

	                        if (currentDateTime.isBefore(admissionDateTime)) {
	                            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
	                                "Current date cannot be earlier than admission date.");
	                        }

	                        long numberOfDays = ChronoUnit.DAYS.between(admissionDateTime, currentDateTime) + 1;
	                        numberOfDays = Math.max(numberOfDays, 1);
	                        roomDetails.put("NoOfDays", numberOfDays);
	                    }
	                }
	            }
	        }
	    }

	    result.put("patientType", patientType);
	    result.put("room", roomDetails);
	    result.put("status", true);

	    return result;
	}
	
	public Map<String, Object> changeInpatientStatus(String patientPartyId, String invoiceId, String type) {
	    Map<String, Object> result = new HashMap<>();
	    AtomicReference<String> patientPartyIdRef = new AtomicReference<>(patientPartyId);
	    if (Utils.isEmpty(patientPartyIdRef.get())) {
	        invoiceRepository.findById(invoiceId).ifPresent(invoice -> {
	        	patientPartyIdRef.set(invoice.getPartyId());
	        });
	    }
	    
        if ("revert".equals(type)) {
        	inpatientAdmissionRepository.findByInvoiceId(invoiceId).ifPresent(admission -> {
        		admission.setDischargeDate(null);
        		admission.setStatus(AdmissionStatus.ADMITTED);
        		admission.setInvoiceId(null);
        		admission.setUpdatedTimestamp(new Date());
        		inpatientAdmissionRepository.save(admission);
        	});
	    } else if ("update".equals(type)) {
        	inpatientAdmissionRepository.findBypatientIdAndStatus(patientPartyIdRef.get(), AdmissionStatus.ADMITTED).ifPresent(admission -> {
        		admission.setDischargeDate(null);
        		admission.setStatus(AdmissionStatus.BILL_GENERATED);
        		admission.setInvoiceId(invoiceId);
        		admission.setUpdatedTimestamp(new Date());
        		inpatientAdmissionRepository.save(admission);
        	});
	    }
        
        if ("revert".equals(type)) {
        	result.put("message", "Room rent reversal was successful. You can now re-add the room rent and proceed with payment.");
        } else if ("update".equals(type)) {
        	result.put("message", "Payment must be equal to or greater than the room rent amount for patient discharge.");
        	Map<String, Object> payment = changeInpatientPayment(invoiceId);
        	if(!Utils.isEmpty(payment) && !Utils.isEmpty(payment.get("message"))
        			&& payment.get("message").toString().equals("payment updated")) {
        		result.put("message", "You can now discharge the patient from the Inpatient Management screen.");
        	}
        }
	    return result;
	}
	
	public Map<String, Object> changeInpatientPayment(String invoiceId) {
	    Map<String, Object> result = new HashMap<>();
	    int roomRentTotal = 0;
		int totalInvoiceAmount = 0;
		Optional<Double> rentTotal =  inpatientAdmissionRepository.findRoomRentTotal(invoiceId);
		if(rentTotal.isPresent()) {
			totalInvoiceAmount = (int) Math.round(paymentService.getPaymentTotal(invoiceId));
			Double getTaxTotal = invoiceService.getTaxTotal(invoiceId);
			Double getDiscountTotal = invoiceService.getDiscountTotal(invoiceId);
			roomRentTotal = !Utils.isEmpty(rentTotal.get()) ? (int) Math.round(Double.parseDouble(rentTotal.get().toString()) + getTaxTotal - getDiscountTotal) : 0;
			if(totalInvoiceAmount >= roomRentTotal) {
				handleUpdateInpatientPayment(invoiceId);
				result.put("message", "payment updated");
			} else {
				handleRevertInpatientPayment(invoiceId);
				result.put("message", "payment reverted");
			}
		}
	    return result;
	}
	
	public void handleUpdateInpatientPayment(String invoiceId) {
        Map<String, Object> value = inpatientAdmissionRepository
                .findCategoryAndAdmissionIdByInvoiceIdAndStatus(invoiceId, AdmissionStatus.BILL_GENERATED);
        if(!Utils.isEmpty(value) && !Utils.isEmpty(value.get("category"))
        		&& !Utils.isEmpty(value.get("admissionId")) && "Room Rent".equalsIgnoreCase(String.valueOf(value.get("category")))) {
            String admissionId = String.valueOf(value.get("admissionId"));
            inpatientAdmissionRepository.findByAdmissionId(admissionId).ifPresent(admission -> {
            	admission.setStatus(AdmissionStatus.BILL_PAID);
            	admission.setUpdatedTimestamp(new Date());
            	inpatientAdmissionRepository.save(admission);
            });
        }
    }

    public void handleRevertInpatientPayment(String invoiceId) {
        Map<String, Object> value = inpatientAdmissionRepository
                .findCategoryAndAdmissionIdByInvoiceIdAndStatus(invoiceId, AdmissionStatus.BILL_PAID);

        if(!Utils.isEmpty(value) && !Utils.isEmpty(value.get("category"))
        		&& !Utils.isEmpty(value.get("admissionId")) && "Room Rent".equalsIgnoreCase(String.valueOf(value.get("category")))) {
            String admissionId = String.valueOf(value.get("admissionId"));
            inpatientAdmissionRepository.findByAdmissionId(admissionId).ifPresent(admission -> {
            	admission.setStatus(AdmissionStatus.BILL_GENERATED);
            	admission.setUpdatedTimestamp(new Date());
            	inpatientAdmissionRepository.save(admission);
            });
        }
    }
    
    public List<Map<String, Object>> getAllBills(String admisionId) {
    	List<Map<String, Object>> response = new ArrayList<>();
    	List<String> invoiceIds = inpatientInvoiceTrackRepository.findInvoiceIdsByAdmissionId(admisionId);
    	for (String invoiceId : invoiceIds) {
    		double invoiceAmount = invoiceService.getInvoiceTotal(invoiceId);
    		double paymentAmount = paymentService.getPaymentTotal(invoiceId);
    		double discountAmount = invoiceService.getDiscountTotal(invoiceId);
    		double taxAmount = invoiceService.getTaxTotal(invoiceId);

    		// Grand Total
    		double grandTotal = invoiceAmount + taxAmount + discountAmount;

    		// Round to 2 decimals
    		grandTotal = Math.round(grandTotal * 100.0) / 100.0;

    		// Remaining Payable
    		double remainingPayable = Math.max(0, grandTotal - paymentAmount);
    		remainingPayable = Math.round(remainingPayable * 100.0) / 100.0;
    		
			if(remainingPayable > 0) {
				response.add(Map.of("invoiceId", invoiceId, "totalAmount", grandTotal, "pendingAmount", remainingPayable));
			}
		}
		return response;
	}

    public boolean checkInvoiceHasRoomRent(String invoiceId) {
        return invoiceItemRepository.countRoomRentItems(invoiceId) > 0;
    }

    public boolean checkInvoiceHasPayment(String invoiceId) {
        return paymentApplicationRepository.countPaymentsByInvoice(invoiceId) > 0;
    }

}

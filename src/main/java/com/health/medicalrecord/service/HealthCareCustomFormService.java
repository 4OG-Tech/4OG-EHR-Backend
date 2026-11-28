package com.health.medicalrecord.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareCustomFormRequestDto;
import com.health.medicalrecord.dto.HealthCareCustomFormResponseDto;
import com.health.medicalrecord.repository.CustomFormListRepository;
import com.health.medicalrecord.repository.HealthCareCustomFormListDataRepository;
import com.health.medicalrecord.repository.HealthCareCustomFormListRepository;
import com.health.model.entity.CustomFormList;
import com.health.model.entity.HealthCareCustomFormList;
import com.health.model.entity.HealthCareCustomFormListData;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareCustomFormService {

	// Services
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	private final HealthCareVisitService visitService;

	// Repositories
	private final CustomFormListRepository customFormListRepository;
	private final HealthCareCustomFormListRepository healthCareCustomFormListRepository;
	private final HealthCareCustomFormListDataRepository healthCareCustomFormListDataRepository;

	// Audit log name
	private static final String MODULE_NAME = "Forms";

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Transactional
	public ResponseEntity<Object> saveForm(HealthCareCustomFormRequestDto request) {
		String partyId = request.getPartyId();
		
		partyId = CurrentUserUtils.getParentId();

		String formTitle = request.getFormTitle();

		if (formTitle == null || formTitle.isEmpty()) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form Title is missing or invalid.");
		}
		Map<String, Object> formDataObj = request.getFormData();

		if (formDataObj == null || formDataObj.isEmpty()) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form Data is missing or invalid.");
		}

		if (request.getFormTitle() != null && customFormListRepository.existsByFormTitle(request.getFormTitle())) {
			throw new GlobalException(ResponseMessage.CUSTOM_FORM_TITLE_EXIST);
		}

		String formData = null;
		try {
			formData = objectMapper.writeValueAsString(formDataObj);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		LocalDateTime fromTime = request.getFromDate();

		boolean status = false;

		String formId = request.getFormId();
		CustomFormList customFormList = new CustomFormList();
		Optional<CustomFormList> optionalForm = customFormListRepository.findById(formId);
		if (optionalForm.isPresent()) {
			customFormList = optionalForm.get();
		} else {
			formId = commonService.getNextSequenceValue("CUSTOM_FORM_LIST");
			customFormList.setFormId(formId);
			status = true;
		}
		customFormList.setPartyId(partyId);
		customFormList.setFormTitle(formTitle);
		customFormList.setFormData(formData);
		customFormList.setFormCode(null);
		customFormList.setFromDate(fromTime);
		customFormList.setCreatedStamp(Utils.getCurrentLocalDateTime());
		customFormList.setLastUpdatedStamp(Utils.getCurrentLocalDateTime());
		customFormList = customFormListRepository.save(customFormList);

		auditService.formsAuditLog(MODULE_NAME, "Create", null, partyId, formId,
				String.format("Forms Created: ( Form : %s )", formTitle));

		return ResponseDTO.gsonResponse(ResponseDTO.created(formId, ResponseMessage.SAVE_SUCCESS));

	}

	@Transactional
	public ResponseEntity<Object> updateForm(HealthCareCustomFormRequestDto request) {
		
			String partyId = request.getPartyId();
			
			partyId = CurrentUserUtils.getParentId();

			String formTitle = request.getFormTitle();

			if (formTitle == null || formTitle.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form Title is missing or invalid.");
			}
			Map<String, Object> formDataObj = request.getFormData();

			if (formDataObj == null || formDataObj.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form Data is missing or invalid.");
			}
			
			String formId = request.getFormId();

			if (formId == null || formId.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form ID is missing or invalid.");
			}
			
			if (request.getFormTitle() != null &&
			        customFormListRepository.existsFormTitleForOtherId(request.getFormTitle(), formId)) {
			        throw new GlobalException(ResponseMessage.CUSTOM_FORM_TITLE_EXIST,
			                "Form title already exists: " + request.getFormTitle());
			    }
			String formData = null;
			try {
				formData = objectMapper.writeValueAsString(formDataObj);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}
			LocalDateTime fromTime = request.getFromDate();

			boolean status = false;


			CustomFormList customFormList = new CustomFormList();
			Optional<CustomFormList> optionalForm = customFormListRepository.findById(formId);
			if (optionalForm.isPresent()) {
				customFormList = optionalForm.get();
			} else {
				formId = commonService.getNextSequenceValue("CUSTOM_FORM_LIST");
				customFormList.setFormId(formId);
				status = true;
			}
			customFormList.setPartyId(partyId);
			customFormList.setFormTitle(formTitle);
			customFormList.setFormData(formData);
			customFormList.setFormCode(null);
			customFormList.setFromDate(fromTime);
			customFormList.setCreatedStamp(Utils.getCurrentLocalDateTime());
			customFormList.setLastUpdatedStamp(Utils.getCurrentLocalDateTime());
			customFormList = customFormListRepository.save(customFormList);

			auditService.formsAuditLog(MODULE_NAME, "Edit", null, partyId, formId,
					String.format("Forms Updated: ( Form : %s )", formTitle));

			return ResponseDTO.gsonResponse(ResponseDTO.created(formId, ResponseMessage.UPDATE_SUCCESS));

	}

	@SuppressWarnings("unchecked")
	public List<HealthCareCustomFormResponseDto> getForms(String partyId) {
		try {
			
			partyId = CurrentUserUtils.getParentId();

			List<CustomFormList> customFormList = customFormListRepository.getFormsByPartyId(partyId);

			return customFormList.stream().map(form -> {
				HealthCareCustomFormResponseDto responseDto = new HealthCareCustomFormResponseDto();
				responseDto.setFormListId(form.getFormId());
				responseDto.setPartyId(form.getPartyId());
				responseDto.setFormTitle(form.getFormTitle());
				responseDto.setFromDate(form.getFromDate());
				responseDto.setThruDate(form.getThruDate());
				responseDto.setCreatedStamp(form.getCreatedStamp());
				responseDto.setLastUpdatedStamp(form.getLastUpdatedStamp());

				try {
					if (form.getFormData() != null && !form.getFormData().isEmpty()) {
						Map<String, Object> formDataMap = objectMapper.readValue(form.getFormData(), Map.class);
						responseDto.setFormData(formDataMap);
					}
				} catch (Exception e) {
					responseDto.setFormData(null);
				}

				return responseDto;
			}).toList();

		} catch (Exception e) {
			throw new GlobalException(ResponseMessage.NOT_FOUND, e.toString());
		}
	}
		
	public List<HealthCareCustomFormResponseDto> getFormsCustomer(String partyId) {
		try {

			partyId = CurrentUserUtils.getParentId();
			

			List<HealthCareCustomFormList> healthCareCustomFormList = healthCareCustomFormListRepository.getFormsCustomerByPartyId(partyId);

			return healthCareCustomFormList.stream().map(form -> {
				HealthCareCustomFormResponseDto responseDto = new HealthCareCustomFormResponseDto();
				responseDto.setFormListId(form.getFormListId());							
				return responseDto;
			}).toList();

		} catch (Exception e) {
			throw new GlobalException(ResponseMessage.NOT_FOUND, e.toString());
		}
	}

	@SuppressWarnings("unchecked")
	public Page<HealthCareCustomFormResponseDto> getForms(String partyId, int page, int size) {
		try {

			partyId = CurrentUserUtils.getParentId();

			Pageable pageable = PageRequest.of(page, size);
			Page<CustomFormList> customFormListPage = customFormListRepository.getFormsByPartyId(partyId, pageable);

			return customFormListPage.map(form -> {
				HealthCareCustomFormResponseDto responseDto = new HealthCareCustomFormResponseDto();
				responseDto.setFormListId(form.getFormId());
				responseDto.setPartyId(form.getPartyId());
				responseDto.setFormTitle(form.getFormTitle());
				responseDto.setFromDate(form.getFromDate());
				responseDto.setThruDate(form.getThruDate());
				responseDto.setCreatedStamp(form.getCreatedStamp());
				responseDto.setLastUpdatedStamp(form.getLastUpdatedStamp());

				try {
					if (form.getFormData() != null && !form.getFormData().isEmpty()) {
						Map<String, Object> formDataMap = objectMapper.readValue(form.getFormData(), Map.class);
						responseDto.setFormData(formDataMap);
					}
				} catch (Exception e) {
					responseDto.setFormData(null);
				}

				return responseDto;
			});

		} catch (Exception e) {
			throw new GlobalException(ResponseMessage.NOT_FOUND, e.toString());
		}
	}

	@Transactional
	public ResponseDTO<Object> deleteForm(String formId) {

		if (!StringUtils.hasText(formId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form ID is missing or invalid.");
		}

		CustomFormList form = customFormListRepository.findById(formId).orElseThrow(
				() -> new GlobalException(ResponseMessage.INVALID_INPUT, "Form ID is invalid or Not Found."));

		customFormListRepository.delete(form);

		auditService.formsAuditLog(MODULE_NAME, "Delete", null, form.getPartyId(), formId,
				String.format("Forms Deleted: ( Form : %s )", form.getFormTitle()));

		return ResponseDTO.success(formId, ResponseMessage.DELETE_MESSAGE);
	}

	@Transactional
	public ResponseDTO<Object> deleteFormEHR(String formId, String visitId, String patientPartyId) {

		if (!StringUtils.hasText(formId) || !StringUtils.hasText(visitId) || !StringUtils.hasText(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Missing param or invalid.");
		}

		Optional<HealthCareCustomFormList> optionalForm = healthCareCustomFormListRepository
				.findByFormListIdAndHealthCareVisitIdAndPartyId(formId, visitId, patientPartyId);

		if (optionalForm.isEmpty()) {
			throw new GlobalException(ResponseMessage.INVALID_INPUT, "Form not found for given IDs.");
		}

		HealthCareCustomFormList formToDelete = optionalForm.get();

		int deletedCount = healthCareCustomFormListRepository.deleteByFormListIdAndHealthCareVisitIdAndPartyId(formId,
				visitId, patientPartyId);

		if (deletedCount == 0) {
			throw new GlobalException(ResponseMessage.INVALID_INPUT, "Delete failed. Form not found.");
		}

		auditService.formsAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, formId,
				String.format("EHR ID: %s Forms Deleted: ( Form : %s )", visitId, formToDelete.getFormTitle()));

		return ResponseDTO.success(formId, ResponseMessage.DELETE_MESSAGE);
	}

	@Transactional
	public ResponseDTO<Object> deleteFormEHRData(String formId) {

		if (!StringUtils.hasText(formId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form ID is missing or invalid.");
		}

		HealthCareCustomFormListData form = healthCareCustomFormListDataRepository.findById(formId).orElseThrow(
				() -> new GlobalException(ResponseMessage.INVALID_INPUT, "Form ID is invalid or Not Found."));

		healthCareCustomFormListDataRepository.delete(form);

		auditService.formsAuditLog(MODULE_NAME, "Delete", form.getHealthCareVisitId(), form.getPartyId(), formId,
				String.format("EHR ID: %s Forms Deleted: ( Form : %s )", form.getHealthCareVisitId(), form.getFormTitle()));

		return ResponseDTO.success(formId, ResponseMessage.DELETE_MESSAGE);
	}

	@Transactional
	public ResponseEntity<Object> addFormEHR(HealthCareCustomFormRequestDto request) {

			String patientPartyId = request.getPatientPartyId();

			if (patientPartyId == null || patientPartyId.isEmpty())
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
						"Patient PartyId  is missing or invalid.");

			String partyId = request.getPartyId();
//			if (partyId == null || partyId.isEmpty())
//				partyId = CurrentUserUtils.getPartyId();
			
			partyId = CurrentUserUtils.getParentId();

			String formTitle = request.getFormTitle();

			if (formTitle == null || formTitle.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form Title is missing or invalid.");
			}
			Map<String, Object> formDataObj = request.getFormData();

			if (formDataObj == null || formDataObj.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form Data is missing or invalid.");
			}

			String formData = null;
			try {
				formData = objectMapper.writeValueAsString(formDataObj);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}
			LocalDateTime fromTime = request.getFromDate();
		
			String formId = request.getFormId();

			if (formId == null || formId.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form ID is missing or invalid.");
			}

			String visitId = Utils.isEmpty(request.getHealthCareVisitId())
					? visitService.createHealthRecord(request.getPatientPartyId())
					: visitService.updateHealthRecord(request.getHealthCareVisitId());

			HealthCareCustomFormList healthCareCustomFormList = new HealthCareCustomFormList();
			Optional<HealthCareCustomFormList> optionalForm = healthCareCustomFormListRepository
					.findByFormListIdAndHealthCareVisitIdAndPartyId(formId, visitId, patientPartyId);
			if (optionalForm.isPresent()) {
				throw new GlobalException(ResponseMessage.CUSTOM_FORM_ALREADY_ADDED, "Form is already added");
			}

			healthCareCustomFormList.setPartyId(patientPartyId);
			healthCareCustomFormList.setFormListId(formId);
			healthCareCustomFormList.setFormTitle(formTitle);
			healthCareCustomFormList.setFormData(formData);
			healthCareCustomFormList.setHealthCareVisitId(visitId);
			healthCareCustomFormList.setFromDate(fromTime);
			healthCareCustomFormList.setParentId(partyId);
			healthCareCustomFormList.setCreatedStamp(Utils.getCurrentLocalDateTime());
			healthCareCustomFormList.setLastUpdatedStamp(Utils.getCurrentLocalDateTime());

			healthCareCustomFormList = healthCareCustomFormListRepository.save(healthCareCustomFormList);

			auditService.formsAuditLog(MODULE_NAME, "Create", visitId, patientPartyId, formId,
					String.format("EHR ID: %s Forms Added: ( Form : %s )", visitId, formTitle));

			return ResponseDTO.gsonResponse(ResponseDTO.created(visitId, ResponseMessage.SAVE_SUCCESS));

	}

	@Transactional
	public ResponseEntity<Object> addFormEHRData(HealthCareCustomFormRequestDto request) {
		

			String patientPartyId = request.getPatientPartyId();

			if (patientPartyId == null || patientPartyId.isEmpty())
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
						"Patient PartyId  is missing or invalid.");

			String formTitle = request.getFormTitle();

			if (formTitle == null || formTitle.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form Title is missing or invalid.");
			}
			Map<String, Object> formDataObj = request.getFormData();

			if (formDataObj == null || formDataObj.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form Data is missing or invalid.");
			}
			String formData = null;
			try {
				formData = objectMapper.writeValueAsString(formDataObj);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}
			
			LocalDateTime fromTime = request.getFromDate();

			boolean status = false;
			String formId = request.getFormId();

			if (formId == null || formId.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Form ID is missing or invalid.");
			}

			String visitId = Utils.isEmpty(request.getHealthCareVisitId())
					? visitService.createHealthRecord(request.getPatientPartyId())
					: visitService.updateHealthRecord(request.getHealthCareVisitId());

			String healthCareFormId = request.getHealthCareFormId();

			HealthCareCustomFormListData healthCareCustomFormListdata = new HealthCareCustomFormListData();
			Optional<HealthCareCustomFormListData> optionalForm = healthCareCustomFormListDataRepository
					.findById(healthCareFormId);
			if (optionalForm.isPresent()) {
				healthCareCustomFormListdata = optionalForm.get();
			} else {
				healthCareFormId = commonService.getNextSequenceValue("HEALTH_CARE_CUSTOM_FORM_LIST_DATA");
				healthCareCustomFormListdata.setHealthCareFormListDataId(healthCareFormId);
				;
				status = true;
			}

			String role = CurrentUserUtils.getRole();
			String userType;

			switch (role) {
			case "HOSPITAL":
			case "HOSPITAL-OWNER":
				userType = "H";
				break;
			case "DOCTOR":
				userType = "D";
				break;
			case "HOSPITAL-USER":
				userType = "U";
				break;
			default:
				userType = "O";
			}
			String userName = CurrentUserUtils.getFullName();

			healthCareCustomFormListdata.setFormListId(formId);
			healthCareCustomFormListdata.setHealthCareVisitId(visitId);
			healthCareCustomFormListdata.setFormTitle(formTitle);
			healthCareCustomFormListdata.setFormData(formData);
			healthCareCustomFormListdata.setPartyId(patientPartyId);
			healthCareCustomFormListdata.setUserType(userType);
			healthCareCustomFormListdata.setFromDate(fromTime);
			healthCareCustomFormListdata.setUserFullName(userName);
			healthCareCustomFormListdata.setUpdatedTimestamp(Utils.getCurrentLocalDateTime());
			healthCareCustomFormListdata.setCreatedStamp(Utils.getCurrentLocalDateTime());
			healthCareCustomFormListdata.setLastUpdatedStamp(Utils.getCurrentLocalDateTime());

			healthCareCustomFormListdata = healthCareCustomFormListDataRepository.save(healthCareCustomFormListdata);

			String action = status ? "Create" : "Edit";
			String actionDesc = status ? "Created" : "Updated";
			auditService.formsAuditLog(MODULE_NAME, action, visitId, patientPartyId, healthCareFormId,
					String.format("EHR ID: %s Forms %s: ( Form : %s )", visitId, actionDesc, formTitle));

			return ResponseDTO.gsonResponse(ResponseDTO.created(visitId, ResponseMessage.SAVE_SUCCESS));		
	}

	@SuppressWarnings("unchecked")
	public Map<String, Object> getFormsEHRData(String visitId) {
		try {
			if (visitId == null || visitId.isEmpty()) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Visit ID is missing or invalid.");
			}

			// Fetch from repositories
			List<HealthCareCustomFormListData> listDataEntities = healthCareCustomFormListDataRepository
					.getFormsByVisitId(visitId);

			List<HealthCareCustomFormList> listEntities = healthCareCustomFormListRepository.getFormsByVisitId(visitId);

			List<HealthCareCustomFormResponseDto> formListData = listDataEntities.stream().map(entity -> {
				HealthCareCustomFormResponseDto dto = new HealthCareCustomFormResponseDto();
				dto.setFormListId(entity.getFormListId());
				dto.setHealthCareFormListDataId(entity.getHealthCareFormListDataId());
				dto.setPartyId(entity.getPartyId());
				dto.setFormTitle(entity.getFormTitle());
				dto.setFromDate(entity.getFromDate());
				dto.setThruDate(entity.getThruDate());
				dto.setCreatedStamp(entity.getCreatedStamp());
				dto.setLastUpdatedStamp(entity.getLastUpdatedStamp());
				dto.setCreatedByUserLogin(entity.getUserFullName());
				dto.setLastUpdatedByUserLogin(entity.getUserFullName());
				try {
					if (entity.getFormData() != null && !entity.getFormData().isEmpty()) {
						dto.setFormData(objectMapper.readValue(entity.getFormData(), Map.class));
					}
				} catch (Exception e) {
					dto.setFormData(null);
				}
				return dto;
			}).toList();

			List<HealthCareCustomFormResponseDto> formList = listEntities.stream().map(entity -> {
				HealthCareCustomFormResponseDto dto = new HealthCareCustomFormResponseDto();
				dto.setFormListId(entity.getFormListId());
				dto.setHealthCareVisitId(entity.getHealthCareVisitId());
				dto.setPartyId(entity.getPartyId());
				dto.setFormTitle(entity.getFormTitle());
				dto.setFromDate(entity.getFromDate());
				dto.setThruDate(entity.getThruDate());
				dto.setCreatedStamp(entity.getCreatedStamp());
				dto.setLastUpdatedStamp(entity.getLastUpdatedStamp());
				try {
					if (entity.getFormData() != null && !entity.getFormData().isEmpty()) {
						dto.setFormData(objectMapper.readValue(entity.getFormData(), Map.class));
					}
				} catch (Exception e) {
					dto.setFormData(null);
				}
				return dto;
			}).toList();

			Map<String, Object> response = new HashMap<>();
			response.put("formListData", formListData);
			response.put("formList", formList);

			return response;

		} catch (Exception e) {
			throw new GlobalException(ResponseMessage.NOT_FOUND, e.toString());
		}
	}

}

package com.health.common.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import com.health.auth.dto.UserCacheData;
import com.health.auth.service.UserContextHolder;
import com.health.common.dto.AuditReportDTO;
import com.health.common.dto.HealthCareAuditDTO;
import com.health.common.repository.HealthCareAuditRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PersonRepository;
import com.health.constants.AppConstants;
import com.health.model.entity.HealthCareAudit;
import com.health.users.dto.PartyRelationshipProjection;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCareAuditService {
    
    private final CommonService commonService;
    private final EntityManager entityManager;
    private final AuditSequenceService auditSequenceService;
    
    private final HealthCareAuditRepository auditRepository;
    private final PartyRelationshipRepository partyRelationshipRepository;
    private final PersonRepository personRepository;
    
    public Page<AuditReportDTO> getAuditReports(String action, String type,
            String doctorPartyId, String patientPartyId,
            Date fromDate, Date thruDate,
            Pageable pageable) {

			StringBuilder sql = new StringBuilder(
			"SELECT PARTY_ID_FROM, PARTY_ID_TO, ACTION, TYPE, DESCRIPTION, TIME_STAMP " +
			"FROM HEALTH_CARE_AUDIT WHERE 1=1"
			);

			StringBuilder countSql = new StringBuilder(
			"SELECT COUNT(*) FROM HEALTH_CARE_AUDIT WHERE 1=1"
			);
			
			Map<String, Object> params = new HashMap<>();
			
			sql.append(" AND PARENT_ID = :parentId");
			countSql.append(" AND PARENT_ID = :parentId");
			params.put("parentId", CurrentUserUtils.getParentId());
			
			
			if (!Utils.isEmpty(action)) {
				sql.append(" AND ACTION = :action");
				countSql.append(" AND ACTION = :action");
				params.put("action", action);
			}
			if (!Utils.isEmpty(type)) {
				 sql.append(" AND LOWER(TYPE) = LOWER(:type)");
				 countSql.append(" AND LOWER(TYPE) = LOWER(:type)");
				 params.put("type", type);
			}
			if (!Utils.isEmpty(doctorPartyId)) {
				sql.append(" AND PARTY_ID_FROM = :partyIdFrom");
				countSql.append(" AND PARTY_ID_FROM = :partyIdFrom");
				params.put("partyIdFrom", doctorPartyId);
			}
			if (!Utils.isEmpty(patientPartyId)) {
				sql.append(" AND PARTY_ID_TO = :partyIdTo");
				countSql.append(" AND PARTY_ID_TO = :partyIdTo");
				params.put("partyIdTo", patientPartyId);
			}
			if (!Utils.isEmpty(fromDate)) {
				sql.append(" AND TIME_STAMP >= :fromDate");
				countSql.append(" AND TIME_STAMP >= :fromDate");
				params.put("fromDate", fromDate);
			}
			if (!Utils.isEmpty(thruDate)) {
				sql.append(" AND TIME_STAMP <= :thruDate");
				countSql.append(" AND TIME_STAMP <= :thruDate");
				params.put("thruDate", thruDate);
			}
	
			sql.append(" ORDER BY CAST(AUDIT_LOG_ID AS UNSIGNED) DESC");
	
			Query dataQuery = entityManager.createNativeQuery(sql.toString());
			Query countQuery = entityManager.createNativeQuery(countSql.toString());
			
			for (Map.Entry<String, Object> entry : params.entrySet()) {
				dataQuery.setParameter(entry.getKey(), entry.getValue());
				countQuery.setParameter(entry.getKey(), entry.getValue());
			}
	
			dataQuery.setFirstResult((int) pageable.getOffset());
			dataQuery.setMaxResults(pageable.getPageSize());
			
			List<Object[]> results = dataQuery.getResultList();
			long total = ((Number) countQuery.getSingleResult()).longValue();
			
			List<AuditReportDTO> reportList = new ArrayList<>();
			
			for (Object[] row : results) {
			String doctorId = (String) row[0];
			String patientId = (String) row[1];
			
			AuditReportDTO dto = new AuditReportDTO();
			dto.setDoctorPartyId(doctorId);
			dto.setPatientPartyId(patientId);
			dto.setAction((String) row[2]);
			dto.setType((String) row[3]);
			dto.setDescription((String) row[4]);
			SimpleDateFormat formatter = new SimpleDateFormat(CurrentUserUtils.getDateFormat()+" hh:mm a");
			dto.setTimestamp(formatter.format((Timestamp) row[5]));
			
			String doctorRole = commonService.getRoleByPartyId(doctorId);
			String patientRole = commonService.getRoleByPartyId(patientId);

			dto.setDoctorName(AppConstants.PATIENT_ROLE.equals(doctorRole) ? "" : getFullName(doctorId));
			dto.setPatientName(AppConstants.PATIENT_ROLE.equals(patientRole) ? getFullName(patientId) : "");
	
			reportList.add(dto);
		}
	
		return new PageImpl<>(reportList, pageable, total);
	}
	
	private String getFullName(String partyId) {
		if (partyId == null) return null;
		List<Object[]> personData = personRepository.findPersonNameByPartyId(partyId);
		if (personData.isEmpty()) return null;
		
		Object[] nameParts = personData.get(0);
		String title = nameParts[2] != null ? nameParts[2].toString()  : "";
		String firstName = nameParts[0] != null ? nameParts[0].toString() : "";
		String lastName = nameParts[1] != null ? nameParts[1].toString() : "";
		
	    return (!Utils.isEmpty(title) ? title + ". " : " ") + firstName + " " + lastName;
	}

    public void saveAudit(HealthCareAuditDTO auditDTO) {
    	
    	auditDTO.setAuditLogId(String.valueOf(auditSequenceService.getNextAuditId()));
        HealthCareAudit healthCareAudit = new HealthCareAudit();
        healthCareAudit.setAuditLogId(auditDTO.getAuditLogId());
        healthCareAudit.setParentId(auditDTO.getParentId());
        healthCareAudit.setPartyIdFrom(auditDTO.getPartyIdFrom());
        healthCareAudit.setPartyIdTo(auditDTO.getPartyIdTo());
        healthCareAudit.setRoleTypeIdFrom(auditDTO.getRoleTypeIdFrom());
        healthCareAudit.setRoleTypeIdTo(auditDTO.getRoleTypeIdTo());
        healthCareAudit.setTimeStamp(Utils.getSQLTimestamp());
        healthCareAudit.setType(auditDTO.getType());
        healthCareAudit.setAction(auditDTO.getAction());
        healthCareAudit.setDescription(auditDTO.getDescription());
        healthCareAudit.setRowId(auditDTO.getRowId());
        healthCareAudit.setMasterType(auditDTO.getMasterType());
        healthCareAudit.setProductId(auditDTO.getProductId());
        UserCacheData user = UserContextHolder.getUser();        	
        if (!Utils.isEmpty(user)) {
        	healthCareAudit.setIpAddress(CurrentUserUtils.getIp());
        	healthCareAudit.setGeoLocation(CurrentUserUtils.getGeoLocation());
        }        	        
        auditRepository.save(healthCareAudit);
    }
    
    public void auditLog(HealthCareAuditDTO auditDTO) {
    	auditDTO.setParentId(CurrentUserUtils.getGrandParentId());
    	auditDTO.setPartyIdFrom(CurrentUserUtils.getPartyId());
    	auditDTO.setRoleTypeIdFrom(CurrentUserUtils.getRole());
        String partyIdTo = auditDTO.getPartyIdTo();
        if(Utils.isEmpty(partyIdTo)) {
        	partyIdTo = CurrentUserUtils.getPartyId();
        }
        List<PartyRelationshipProjection>  partylist =  partyRelationshipRepository.findByPartyIdTo(partyIdTo);
        if(!partylist.isEmpty()) {
        	auditDTO.setRoleTypeIdTo(partylist.get(0).getRoleTypeIdTo());
            auditDTO.setPartyIdTo(partyIdTo);
        }
        
        saveAudit(auditDTO);
    }
    
    public void logSignIn(HealthCareAuditDTO auditDTO) {
    	if(!Utils.isEmpty(auditDTO)) {
    		auditDTO.setAction("SignIn");
            auditDTO.setType("SignIn");
            auditDTO.setMasterType("SignIn");
            auditDTO.setDescription("Account(KDID : " + auditDTO.getPartyIdTo() + ") has signed in ");
            auditDTO.setRowId(auditDTO.getPartyIdTo());
            saveAudit(auditDTO);
    	}
    }
    
    public void logSignUp(HealthCareAuditDTO auditDTO) {
    	if(!Utils.isEmpty(auditDTO)) {
    		auditDTO.setAction("SignUp");
            auditDTO.setType("SignUp");
            auditDTO.setMasterType("SignUp");
            auditDTO.setRowId(auditDTO.getPartyIdTo());
            saveAudit(auditDTO);
    	}
    }
    
    public void logSignOut(HealthCareAuditDTO auditDTO) {
    	if(!Utils.isEmpty(auditDTO)) {
    		auditDTO.setAction("SignOut");
            auditDTO.setType("SignOut");
            auditDTO.setMasterType("SignOut");
            auditDTO.setRowId(auditDTO.getPartyIdTo());
            auditDTO.setDescription("Account(KDID : " + auditDTO.getPartyIdTo() + ") has signed out");
            saveAudit(auditDTO);
    	}
    }
    
    public void logPassword(HealthCareAuditDTO auditDTO) {
    	if(!Utils.isEmpty(auditDTO)) {
            List<PartyRelationshipProjection>  partylist =  partyRelationshipRepository.findByPartyIdTo(auditDTO.getPartyIdTo());
            auditDTO.setParentId(partylist.get(0).getPartyIdFrom());
            auditDTO.setPartyIdFrom(partylist.get(0).getPartyIdTo());
            auditDTO.setRoleTypeIdFrom(partylist.get(0).getRoleTypeIdFrom());
            auditDTO.setRoleTypeIdTo(partylist.get(0).getRoleTypeIdTo());
            auditDTO.setRowId(auditDTO.getPartyIdTo());
            auditDTO.setType("Settings");
            auditDTO.setMasterType("Settings");
            if(!partylist.get(0).getRoleTypeIdTo().equals("PATIENT")) {
            	saveAudit(auditDTO);
            }
    	}
        
    }
    
    public void ehrAuditLog(String module, String action, String healthCareVisitId, String patientId, String rowId) {
    	ehrAuditLog(module, action, healthCareVisitId, patientId, rowId, null);
    }
    
    public void ehrAuditLog(String module, String action, String healthCareVisitId, String patientId, String rowId,String description) {
    	String logAction = action.equals("Update")? "edited" : action;
    	try {
        	HealthCareAuditDTO auditDTO = new HealthCareAuditDTO();
            auditDTO.setMasterType("EHR");
            auditDTO.setType(module);
            auditDTO.setAction(action.equals("Update")? "Edit":action);
            auditDTO.setProductId(healthCareVisitId);
            auditDTO.setPartyIdTo(patientId);
            auditDTO.setRowId(rowId);
            if(Utils.isEmpty(description)) {
            	auditDTO.setDescription(String.format("EHR ID: %s - %s %s",healthCareVisitId,module.replace(" ", "-"),logAction.endsWith("d") ? logAction : logAction + "d"));
            }
            else {
            	auditDTO.setDescription(description);
            }
            

            auditLog(auditDTO);
    	} catch (Exception e) {
    	    log.warn("EHR Audit logging failed", e);
    	}
    }
        
    public void formsAuditLog(String module, String action, String healthCareVisitId, String patientId, String formId, String description) {
    	
    	try {
        	HealthCareAuditDTO auditDTO = new HealthCareAuditDTO();
            auditDTO.setMasterType("FORM");
            auditDTO.setType(module);
            auditDTO.setAction(action);
            auditDTO.setProductId(healthCareVisitId);
            auditDTO.setPartyIdTo(patientId);
            auditDTO.setRowId(formId);            
            auditDTO.setDescription(description);
            
            auditLog(auditDTO);
    	} catch (Exception e) {
    	    log.warn("EHR Audit logging failed", e);
    	}
    }
    
    //Common log for basic description
    public void commonAuditLog(String module,String moduleType, String action, String partyIdTo, String rowId,String description) {
    	try {
        	HealthCareAuditDTO auditDTO = new HealthCareAuditDTO();
            auditDTO.setMasterType(module);
            auditDTO.setType(moduleType);
            auditDTO.setAction(action.equals("Update")? "Edit":action);
            auditDTO.setProductId(null);
            auditDTO.setPartyIdTo(partyIdTo);
            auditDTO.setRowId(rowId);
            auditDTO.setDescription(description);

            auditLog(auditDTO);
    	} catch (Exception e) {
    	    log.warn("Audit logging failed for "+ moduleType, e);
    	}
    }
}

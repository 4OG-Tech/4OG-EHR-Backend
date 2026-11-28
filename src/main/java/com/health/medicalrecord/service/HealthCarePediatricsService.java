package com.health.medicalrecord.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.BmiComparisonProjection;
import com.health.medicalrecord.dto.HeadCircumferenceComparisonProjection;
import com.health.medicalrecord.dto.HealthCarePediatricsDTO;
import com.health.medicalrecord.dto.HeightMonthlyProjection;
import com.health.medicalrecord.dto.PediatricsBasicInfoDTO;
import com.health.medicalrecord.dto.WeightComparisonProjection;
import com.health.medicalrecord.dto.WhoGrowthForHeightAndWeight;
import com.health.medicalrecord.repository.HealthCarePediatricsRepository;
import com.health.model.entity.HealthCarePediatrics;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCarePediatricsService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	private final HealthCarePediatricsRepository healthCarePediatricsRepository;
	private final PersonRepository personRepository;
	
	private static final String MODULE_NAME = "Pediatrics";
	
	
	public List<HealthCarePediatricsDTO> getPediatrics(String visitId) {
		
		if(Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit ID cannot be null or empty");
		}
		
		HealthCarePediatrics pediatrics = healthCarePediatricsRepository.findByHealthCareVisitId(visitId).orElse(null);	
	    if (pediatrics == null) {
	        return null; // or use: return ResponseEntity.noContent().build();
	    }
	    
		HealthCarePediatricsDTO dto = new HealthCarePediatricsDTO();
		dto.setHealthCarePediatricsId(pediatrics.getHealthCarePediatricsId());
		dto.setHealthCareVisitId(pediatrics.getHealthCareVisitId());
		dto.setPatientPartyId(pediatrics.getPartyId());
		dto.setSkin(pediatrics.getSkin());
		dto.setHeartSounds(pediatrics.getHeartSounds());
		dto.setBreathSounds(pediatrics.getBreathSounds());
		dto.setAbdomen(pediatrics.getAbdomen());
		dto.setComplications(pediatrics.getComplications());
		dto.setChronicConditions(pediatrics.getChronicConditions());
		dto.setNutritionConcerns(pediatrics.getNutritionConcerns());
		dto.setInfections(pediatrics.getInfections());
		dto.setCreateDated(pediatrics.getCreatedStamp().toString());
	    dto.setLastUpdated(pediatrics.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(pediatrics.getDoctorPartyId()));
		
		List<HealthCarePediatricsDTO> pediatricsList = new ArrayList<>();
		pediatricsList.add(dto);
		return pediatricsList;
		
	}
	
	public PediatricsBasicInfoDTO getVitalData(String visitId, String patientPartyId) {

		List <Object[]> personInfo = personRepository.findSexualOrientationAndBirthDate(patientPartyId);
	    String gender = personInfo.get(0)[0] != null ? personInfo.get(0)[0].toString() : null;
	    Object dateObj = personInfo.get(0)[1];
	    LocalDate birthDate = null;
	    int months = 0;
	    int years = 0;

	    if (dateObj instanceof java.sql.Date) {
	        birthDate = ((java.sql.Date) dateObj).toLocalDate();
	    } else if (dateObj instanceof java.util.Date) {
	        birthDate = ((java.util.Date) dateObj).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	    }
	    PediatricsBasicInfoDTO dto = new PediatricsBasicInfoDTO();

	    if (Utils.isEmpty(birthDate)) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND,
	                "The Date of Birth not found for patient ID: " + patientPartyId);
	    } else {
	        dto.setAge(Utils.calculateAge(birthDate));
	        LocalDate currentDate = LocalDate.now();
	        Period period = Period.between(birthDate, currentDate);
	        months = period.getMonths();
	        years = period.getYears();
	        
	        if(years >= 5 ) {
	        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient age should be less than 5 years for Pediatrics");
	        }
	    }

	    // HEIGHT
	    List<Object[]> heightData = healthCarePediatricsRepository.findvisitRaw("Height", visitId);
	    if (heightData == null || heightData.isEmpty()) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND,
	                "The Height data not found for visit ID: " + visitId);
	    } else {
	        String heightValue = heightData.get(0)[1].toString(); // e.g. '5-7' or '66'
	        String heightUnit = heightData.get(0)[2].toString();  // e.g. 'ft-in' or 'inches'

	        double heightInCm = 0.0;
	        try {
	            if ("inches".equalsIgnoreCase(heightUnit)) {
	                heightInCm = Double.parseDouble(heightValue) * 2.54;
	            } else if ("ft-in".equalsIgnoreCase(heightUnit)) {
	                String[] parts = heightValue.split("-");
	                int feet = Integer.parseInt(parts[0].trim());
	                int inches = Integer.parseInt(parts[1].trim());
	                heightInCm = (feet * 12 + inches) * 2.54;
	            } else {
	                // Assume it's already in cm
	                heightInCm = Double.parseDouble(heightValue);
	            }
	        } catch (Exception e) {
	            throw new GlobalException(ResponseMessage.NOT_FOUND,
	                    "Invalid height format for visit ID: " + visitId);
	        }

	        dto.setHeight(String.format("%.2f cm", heightInCm));
	        Double rawZScore = healthCarePediatricsRepository.getHeightForAgeZScore(months,gender,heightInCm);

	        Double roundedZScore = rawZScore != null
	            ? BigDecimal.valueOf(rawZScore).setScale(2, RoundingMode.HALF_UP).doubleValue()
	            : null;

	        dto.setHeightForAgeZScore(roundedZScore);
	    }

	    // WEIGHT
	    List<Object[]> weightData = healthCarePediatricsRepository.findvisitRaw("Weight", visitId);
	    if (weightData == null || weightData.isEmpty()) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND,
	                "The Weight data not found for visit ID: " + visitId);
	    } else {
	        String weightValue = weightData.get(0)[1].toString(); // e.g. '2.80'
	        String weightUnit = weightData.get(0)[2].toString();  // e.g. 'pounds'

	        double weightInKg = 0.0;
	        try {
	            if ("pounds".equalsIgnoreCase(weightUnit)) {
	                weightInKg = Double.parseDouble(weightValue) * 0.453592;
	            } else {
	                weightInKg = Double.parseDouble(weightValue); // Already in kg
	            }
	        } catch (Exception e) {
	            throw new GlobalException(ResponseMessage.NOT_FOUND,
	                    "Invalid weight format for visit ID: " + visitId);
	        }

	        dto.setWeight(String.format("%.2f kg", weightInKg));
	        //dto.setWeightForAgeZScore(healthCarePediatricsRepository.getWeightForAgeZScore(months,gender,weightInKg));
	        Double rawZScore = healthCarePediatricsRepository.getWeightForAgeZScore(months, gender, weightInKg);

	        Double roundedZScore = rawZScore != null
	            ? BigDecimal.valueOf(rawZScore).setScale(2, RoundingMode.HALF_UP).doubleValue()
	            : null;

	        dto.setWeightForAgeZScore(roundedZScore);
	    }

	    // HEAD CIRCUMFERENCE
	    List<Object[]> headCircumferenceData = healthCarePediatricsRepository.findvisitRaw("Head Circumference", visitId);
	    if (headCircumferenceData == null || headCircumferenceData.isEmpty()) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND,
	                "The Head Circumference data not found for visit ID: " + visitId);
	    } else {
	        String headValue = headCircumferenceData.get(0)[1].toString(); // e.g. '14.2'
	        String headUnit = headCircumferenceData.get(0)[2].toString();  // e.g. 'inches'

	        double headCm = 0.0;
	        try {
	            if ("inches".equalsIgnoreCase(headUnit)) {
	                headCm = Double.parseDouble(headValue) * 2.54;
	            } else {
	                headCm = Double.parseDouble(headValue); // Assume cm
	            }
	        } catch (Exception e) {
	            throw new GlobalException(ResponseMessage.NOT_FOUND,"Invalid head circumference format for visit ID: " + visitId);
	        }

	        dto.setHeadCircumference(String.format("%.2f cm", headCm));
	        
	        Double rawZScore = healthCarePediatricsRepository.getHeadCircumferenceZScore(months,gender,headCm);

	        Double roundedZScore = rawZScore != null ? BigDecimal.valueOf(rawZScore).setScale(2, RoundingMode.HALF_UP).doubleValue(): null;

	        dto.setHeadCircumferenceForAgeZScore(roundedZScore);
	    }

	    // BMI
	    List<Object[]> bmiData = healthCarePediatricsRepository.findvisitRaw("BMI", visitId);
	    if (bmiData == null || bmiData.isEmpty()) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND,
	                "The BMI data not found for visit ID: " + visitId);
	    } else {
	        String bmiValue = bmiData.get(0)[1].toString();
	        dto.setBmi(bmiValue); // BMI is unitless
	        Double rawZScore = healthCarePediatricsRepository.getBmiForAgeZScore(months,gender,Double.parseDouble(bmiValue));

	        Double roundedZScore = rawZScore != null
	            ? BigDecimal.valueOf(rawZScore).setScale(2, RoundingMode.HALF_UP).doubleValue()
	            : null;

	        dto.setBmiForAgeZScore(roundedZScore);
	    }
	    
	    
	   // Fetch latest weight
	    List<Object[]> weightData1 = healthCarePediatricsRepository.findvisitRaw("Weight", visitId);
	    if (weightData1 == null || weightData1.isEmpty()) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Weight data not found for visit ID: " + visitId);
	    }
	    String weightStr = weightData1.get(0)[1].toString();
	    dto.setWeight(weightStr);

	    // Fetch latest height
	    List<Object[]> heightData1 = healthCarePediatricsRepository.findvisitRaw("Height", visitId);
	    if (heightData1 == null || heightData1.isEmpty()) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Height data not found for visit ID: " + visitId);
	    }
	    String heightStr = heightData1.get(0)[1].toString();
	    dto.setHeight(heightStr);

	    double weight = Double.parseDouble(weightStr);
	    double height = Double.parseDouble(heightStr);

	    Double rawZScore = healthCarePediatricsRepository.getWeightForHeightZScore(birthDate, gender, height, weight);

	    Double roundedZScore = rawZScore != null
	        ? BigDecimal.valueOf(rawZScore).setScale(2, RoundingMode.HALF_UP).doubleValue()
	        : null;

	    dto.setWeightForHeightZscore(roundedZScore);

	    return dto;
	}

	
	
	public ResponseEntity<Object> saveAndUpdatePediatrics(HealthCarePediatricsDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPatientPartyId();
		String pediatricsId = dto.getHealthCarePediatricsId();
		
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		boolean status = false;
		//create and update health record visit Status	
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCarePediatrics pediatrics;
		
		if(Utils.isEmpty(pediatricsId)) {
			Optional<HealthCarePediatrics> optionalPediatrics = healthCarePediatricsRepository.findByHealthCareVisitId(visitId);
			
			if (optionalPediatrics.isPresent()) {
		        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"Pediatrics record already exists for visit ID: " + visitId);
		    }
			
			pediatricsId = commonService.getNextSequenceValue("HEALTH_CARE_PEDIATRICS_ID");
			pediatrics = new HealthCarePediatrics();
			pediatrics.setHealthCarePediatricsId(pediatricsId);
			status = true;
		}
		else {
			// Fetch existing record (or throw exception if not found)
			pediatrics = healthCarePediatricsRepository.findById(pediatricsId)
		        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Pediatrics record not found!"));
		}
		pediatrics.setHealthCareVisitId(visitId);
		pediatrics.setPartyId(patientPartyId);
		pediatrics.setDoctorPartyId(CurrentUserUtils.getPartyId());
		pediatrics.setSkin(dto.getSkin());
		pediatrics.setHeartSounds(dto.getHeartSounds());
		pediatrics.setBreathSounds(dto.getBreathSounds());
		pediatrics.setAbdomen(dto.getAbdomen());
		pediatrics.setComplications(dto.getComplications());
		pediatrics.setChronicConditions(dto.getChronicConditions());
		pediatrics.setNutritionConcerns(dto.getNutritionConcerns());
		pediatrics.setInfections(dto.getInfections());
		
		healthCarePediatricsRepository.save(pediatrics);
		
		dto.setHealthCarePediatricsId(pediatricsId);
		dto.setHealthCareVisitId(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,pediatricsId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	public ResponseEntity<Object> deletePediatrics(String pediatricsId) {
		
		if(Utils.isEmpty(pediatricsId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Pediatrics ID is invalid ");
		}
		
		Optional<HealthCarePediatrics> optionalPediatrics = healthCarePediatricsRepository.findById(pediatricsId);
		if (!optionalPediatrics.isPresent()) {
			throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Pediatrics record not found for ID: " + pediatricsId);
		}
		
		HealthCarePediatrics pediatrics = optionalPediatrics.get();
		String visitId = pediatrics.getHealthCareVisitId();
		String patientPartyId = pediatrics.getPartyId();
		
		
		healthCarePediatricsRepository.delete(pediatrics);
		healthCareVisitService.updateVisit(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId,pediatricsId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
		
	}
	
	
	
	public Map<String, Object> getTrendsChartForPediatrics(String patientPartyId) {
		
		if(Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
		}
		
		Map<String, Object> patientInfo =healthCarePediatricsRepository.getPersonInfo(patientPartyId);
	    Date birthDate = (Date) patientInfo.get("BIRTH_DATE");
	    String gender = (String) patientInfo.get("GENDER").toString();
	    
	    List<WeightComparisonProjection> weightData = healthCarePediatricsRepository.getWeightComparisonData(patientPartyId, birthDate, gender);
	    
	    List<HeightMonthlyProjection> heightData = healthCarePediatricsRepository.getHeightComparisonData(patientPartyId, birthDate, gender);
	    
	    List<BmiComparisonProjection> bmiData = healthCarePediatricsRepository.getBMIComparisonData(patientPartyId, birthDate, gender);
	    
	    List<WhoGrowthForHeightAndWeight> heightAndWeightData = healthCarePediatricsRepository.findGrowthByPartyIdAndBirthDateAndGender(patientPartyId, birthDate,gender);
	    
	    List<HeadCircumferenceComparisonProjection> headCircumferenceData = healthCarePediatricsRepository.getHeadCircumferenceComparisonData(patientPartyId, birthDate, gender);
	    
		Map<String, Object> response = Map.of(
				"weightData", weightData,
				"heightData",heightData ,
				"bmiData", bmiData,
				"headCircumferenceData", headCircumferenceData,
				"heightAndWeightData",heightAndWeightData
		);
		
		return response;
		
	}

}

package com.health.medicalrecord.service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.VitalDto;
import com.health.medicalrecord.dto.VitalsDto;
import com.health.medicalrecord.repository.HealthCareLaboratoryRepository;
import com.health.medicalrecord.repository.HealthCareResultsRepository;
import com.health.model.entity.HealthCareLaboratory;
import com.health.model.entity.HealthCareResults;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class HealthCareVitalService {

    private final HealthCareVisitService healthCareVisitService;
    private final CommonService commonService;
    private final HealthCareAuditService auditService;
    private final HealthCareVisitService visitService;
    
    private final HealthCareLaboratoryRepository healthCareLaboratoryRepository;
    private final HealthCareResultsRepository healthCareResultRepository;
    
    private static final String MODULE_NAME ="Vitals";
    
    public List<VitalsDto> getVitalsByVisit(String visitId) {
    	
    	if(Utils.isEmpty(visitId)) {
    		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit ID is missing or invalid.");
    	}
        List<Object[]> resultList = healthCareResultRepository.findVitalsData(visitId);
        if (resultList.isEmpty()) return Collections.emptyList();

        // Group by healthCareLaboratoryId
        Map<String, List<Object[]>> groupedByLabId = resultList.stream()
        	    .collect(Collectors.groupingBy(
        	        row -> (String) row[0],
        	        LinkedHashMap::new, // maintain insertion order
        	        Collectors.toList()
        	    ));


        List<VitalsDto> vitalsDtoList = new ArrayList<>();

        for (Map.Entry<String, List<Object[]>> entry : groupedByLabId.entrySet()) {
            List<Object[]> labRows = entry.getValue();
            Object[] firstRow = labRows.get(0);

            VitalsDto dto = new VitalsDto();
            dto.setLaboratoryId((String) firstRow[0]);
            dto.setHealthCareVisitId((String) firstRow[1]);
            dto.setPatientPartyId((String) firstRow[2]);
            dto.setDoctorPartyId((String) firstRow[3]);

            List<VitalDto> vitals = labRows.stream().map(row -> {
                VitalDto vital = new VitalDto();
                vital.setResultId((String) row[4]);
                vital.setType((String) row[5]);
                if((boolean) row[5].equals("Other")) {
                	vital.setResult((String) row[11]);
                }
                else {
                	vital.setResult((String) row[6]);
                }
                vital.setUnit((String) row[7]);
                vital.setResultUnit((String) row[8]); 
                vital.setReferenceRange((String) row[9]);
                vital.setAbnormal((String) row[10]);
                vital.setCreateDated((String) row[12]);
                vital.setLastUpdated((String) row[13]);
                vital.setCreatedBy((String) row[14]);
                return vital;
            }).collect(Collectors.toList());

            dto.setVitals(vitals);
            vitalsDtoList.add(dto);
        }

        return vitalsDtoList;
    }
    
    public Page<VitalsDto> getVitalsByPatientWithSearch(String patientPartyId, String visitId, String search, Pageable pageable) {
        if (Utils.isEmpty(patientPartyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Patient ID is missing or invalid.");
        }

        // Step 1: Get paged lab IDs
        Page<String> labIdPage = healthCareResultRepository.findDistinctLabIdsByPatient(patientPartyId, visitId, search, pageable);
        if (labIdPage.isEmpty()) return Page.empty(pageable);

        // Step 2: Get all rows for these lab IDs
        List<Object[]> rows = healthCareResultRepository.findVitalsByLabIds(labIdPage.getContent());

        // Step 3: Group and map
        //Map<String, List<Object[]>> grouped = rows.stream().collect(Collectors.groupingBy(row -> (String) row[0]));
        
        Map<String, List<Object[]>> groupedByLabId = rows.stream()
        	    .collect(Collectors.groupingBy(
        	        row -> (String) row[0],
        	        LinkedHashMap::new, // maintain insertion order
        	        Collectors.toList()
        	    ));
        List<VitalsDto> vitalsDtoList = new ArrayList<>();

        for (Map.Entry<String, List<Object[]>> entry : groupedByLabId.entrySet()) {
            List<Object[]> labRows = entry.getValue();
            Object[] firstRow = labRows.get(0);

            VitalsDto dto = new VitalsDto();
            dto.setLaboratoryId((String) firstRow[0]);
            dto.setHealthCareVisitId((String) firstRow[1]);
            dto.setPatientPartyId((String) firstRow[2]);
            dto.setDoctorPartyId((String) firstRow[3]);

            List<VitalDto> vitals = labRows.stream().map(row -> {
                VitalDto vital = new VitalDto();
                vital.setResultId(row[4] != null ? row[4].toString() : null);
                vital.setType((String) row[5]);
                if((boolean) row[5].equals("Other")) {
                	vital.setResult((String) row[11]);
                }
                else {
                	vital.setResult((String) row[6]);
                }
                vital.setUnit((String) row[7]);
                vital.setResultUnit((String) row[8]);
                vital.setReferenceRange((String) row[9]);
                vital.setAbnormal(row[10] != null ? row[10].toString() : null);
                return vital;
            }).collect(Collectors.toList());

            dto.setVitals(vitals);
            vitalsDtoList.add(dto);
        }

        return new PageImpl<>(vitalsDtoList, pageable, labIdPage.getTotalElements());
    }



    @Transactional
    public ResponseEntity<Object> saveVitals(VitalsDto dto) {
        
        String visitId = dto.getHealthCareVisitId();
        String laboratoryId = dto.getLaboratoryId();
        String doctorPartyId = CurrentUserUtils.getPartyId();
        String patientPartyId = dto.getPatientPartyId();
        
        if(Utils.isEmpty(patientPartyId)) {
        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid ");
        }
        
        boolean status = false;
    	if(Utils.isEmpty(visitId)) {
    		visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}
        
        // Save to HEALTH_CARE_LABORATORY table
        HealthCareLaboratory laboratory = new HealthCareLaboratory();
        Optional<HealthCareLaboratory> optionalLaboratory = healthCareLaboratoryRepository.findById(laboratoryId);
        if(optionalLaboratory.isPresent()) {
        	laboratory = optionalLaboratory.get();
        }
        else{
        	laboratoryId = commonService.getNextSequenceValue("HEALTH_CARE_LABORATORY");
        	laboratory.setHealthCareLaboratoryId(laboratoryId);
        	status = true;
        }
        laboratory.setHealthCareVisitId(visitId);
        laboratory.setPartyId(patientPartyId);
        laboratory.setDoctorPartyId(doctorPartyId);
        laboratory.setFromDate(Utils.getSQLTimestamp());
        laboratory.setTestOrder("MULTI_VITAL");
        laboratory.setUserType(commonService.getUserType(CurrentUserUtils.getRole()));
        laboratory.setUserFullname(CurrentUserUtils.getFullName());
        healthCareLaboratoryRepository.save(laboratory);
        
        for (VitalDto vital : dto.getVitals()) {
            if (!isValidVital(vital)) {
                continue;
            }

            HealthCareResults result = new HealthCareResults();
            String resultId = vital.getResultId();
            Optional<HealthCareResults> optionalResult = healthCareResultRepository.findById(resultId);

            if (optionalResult.isPresent()) {
                result = optionalResult.get();
            } else {
                resultId = commonService.getNextSequenceValue("HEALTHCARE_TEST_RESULT_ID");
                result.setHealthCareResultId(resultId);
                status = true;
            }
            result.setHealthCareLaboratoryId(laboratoryId);
            result.setHealthCareVisitId(visitId);
            result.setPartyId(dto.getPatientPartyId());
            result.setResultLoincNum(vital.getResultUnit());
            result.setDescription(vital.getType());
            if(vital.getType().equals("Other")) {
            	result.setShortDescription(vital.getResult());
            }
            else {
            	result.setResult(vital.getResult());
            }
            
            result.setAbnormal(vital.getAbnormal());
            result.setResultUnit(vital.getUnit());
            result.setReferenceRange(vital.getReferenceRange());
            result.setTestOrder("VITAL");
            result.setFromDate(Utils.getSQLTimestamp());
            result.setUserType(commonService.getUserType(CurrentUserUtils.getRole()));
            result.setUserFullName(CurrentUserUtils.getFullName());
            healthCareResultRepository.save(result);
            vital.setResultId(resultId);
        }
        
        dto.setHealthCareVisitId(visitId);
        dto.setLaboratoryId(laboratoryId);
        
        visitService.updateVisit(visitId);
        
     // Build audit log
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), laboratoryId);

        if(status) {
        	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
        }
        else {
        	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
        }
    }
    private boolean isValidVital(VitalDto vital) {
    	if (!Utils.isEmpty(vital.getResultId())) {
    	    Optional<HealthCareResults> optionalResult = healthCareResultRepository.findById(vital.getResultId());
    	    if (optionalResult.isPresent()) {
    	        if(Utils.isEmpty(vital.getResult())) {
    	            // Delete the vital data
    	            healthCareResultRepository.delete(optionalResult.get());
    	            return false;
    	        }
    	    }
    	}

        return switch (vital.getType().trim()) {
        case "Weight" -> isValidWeight(vital.getResult(), vital.getUnit());
        case "Height", "Height at age > 25" -> isValidHeight(vital.getResult(), vital.getUnit());
        case "Systolic BP", "Diastolic BP" -> isValidBP(vital.getResult());
        case "Heart rate/Pulse" -> isValidHeartRate(vital.getResult(), vital.getUnit());
        case "Temperature" -> isValidTemperature(vital.getResult(), vital.getUnit());
        case "Oxygen Saturation" -> isValidOxygenSaturation(vital.getResult(), vital.getUnit());
        case "Glucose by Glucometer" -> isValidGlucose(vital.getResult(), vital.getUnit());
        case "Respiratory rate" -> isValidRespiratory(vital.getResult(), vital.getUnit());
        case "BMI" -> isValidBmi(vital.getResult(), vital.getUnit());
        case "Head Circumference" -> isValidHeadCircumference(vital.getResult(), vital.getUnit());
        case "Other" -> isValidDescription(vital.getResult());
        default -> throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Unknown vital type: " + vital.getType());
    };

    }
    
 // Unified validation methods
    private static boolean isValidDescription(String description) {
    	
    	if(description.length() > 3000) {
		    throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Other vitals input is too long.");
		}
    	else {
    		return true;
    	}
    }
    
    private static boolean isValidWeight(String result, String unit) {
    	if (Utils.isEmpty(result)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Weight value is missing.");
        }
        return isValidMeasurement(result, unit, List.of("kilograms", "pounds"), 1, 1000, value ->
            "pounds".equals(unit) ? value / 2.2046 : value
        );
    }

    private static boolean isValidHeight(String result, String unit) {
        if (Utils.isEmpty(result)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Height value is missing.");
        }

        try {
            double heightInMeters = switch (unit) {
                case "ft-in" -> {
                    String[] parts = result.split("['\\- ]");
                    if (parts.length != 2) {
                        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Height in ft-in format must have both feet and inches (e.g., 5'8).");
                    }
                    double feet = Double.parseDouble(parts[0]);
                    double inches = Double.parseDouble(parts[1].split("\"")[0]);
                    yield (feet * 12 + inches) * 2.54 / 100;
                }
                case "inches" -> Double.parseDouble(result) * 2.54 / 100;
                case "cm" -> Double.parseDouble(result) / 100;
                default -> throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Unsupported height unit: " + unit);
            };

            if (heightInMeters < 0.25 || heightInMeters > 3.1) {
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Please enter a valid Height.");
            }

            return true;
        } catch (NumberFormatException e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid numeric value for height: " + result);
        }
    }

    private static boolean isValidBP(String result) {
        return isValidNumericValue(result, 1, 300, "Blood Pressure");
    }

    private static boolean isValidHeartRate(String result, String unit) {
        if (!"beats/min".equals(unit)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid unit for heart rate: " + unit);
        }
        return isValidNumericValue(result, 1, 999, "Heart Rate");
    }

    private static boolean isValidTemperature(String result, String unit) {
        if (!List.of("deg F", "deg C").contains(unit)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid temperature unit: " + unit);
        }
        return isValidNumericValue(result, 1, 999, "Temperature");
    }

    private static boolean isValidOxygenSaturation(String result, String unit) {
        if (!"%".equals(unit)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Oxygen saturation must be expressed as a percentage.");
        }
        return isValidNumericValue(result, 1, 999, "Oxygen Saturation");
    }

    private static boolean isValidGlucose(String result, String unit) {
        if (!List.of("mg/dL", "mmol/L").contains(unit)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid glucose unit: " + unit);
        }
        return isValidNumericValue(result, 1, 999, "Glucose");
    }

    private static boolean isValidRespiratory(String result, String unit) {
        if (!"breaths/min".equals(unit)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid respiratory rate unit: " + unit);
        }
        return isValidNumericValue(result, 1, 1000, "Respiratory Rate");
    }

    private static boolean isValidBmi(String result, String unit) {
        if (!"kg/m2".equals(unit)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid BMI unit: " + unit);
        }
        return isValidNumericValue(result, 1, 200, "BMI");
    }

    private static boolean isValidHeadCircumference(String result, String unit) {
        if (!List.of("cm", "inches").contains(unit)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid head circumference unit: " + unit);
        }
        return isValidNumericValue(result, 1, 1000, "Head Circumference");
    }

    // Helper methods
    private static boolean isValidMeasurement(String value, String unit, List<String> validUnits, double min, double max, Function<Double, Double> converter) {
        if (Utils.isEmpty(value)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Value is missing.");
        }

        if (!validUnits.contains(unit)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid unit: " + unit + ". Allowed units: " + validUnits);
        }

        if (!value.matches(AppConstants.REGEX_DECIMAL_NUMBER)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Value must be a valid number.");
        }

        try {
            double parsed = converter.apply(Double.parseDouble(value));
            if (parsed < min || parsed > max) {
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Value must be between " + min + " and " + max + ".");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid numeric format: " + value);
        }
    }

    private static boolean isValidNumericValue(String value, double min, double max, String fieldLabel) {
        if (Utils.isEmpty(value)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,fieldLabel + " value is missing.");
        }

        if (!value.matches(AppConstants.REGEX_DECIMAL_NUMBER)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,fieldLabel + " must be a valid number.");
        }

        try {
            double parsed = Double.parseDouble(value);
            if (parsed < min || parsed > max) {
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,fieldLabel + " must be between " + min + " and " + max + ".");
            }
            return true;
        } catch (NumberFormatException e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid numeric format for " + fieldLabel + ": " + value);
        }
    }


    
    @Transactional
    public ResponseDTO<Object> deleteVitals(String laboratoryId) {
    	if (Utils.isEmpty(laboratoryId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Laboratory ID is missing or invalid.");
        }
    	
    	Optional<HealthCareLaboratory> optionalLaboratory = healthCareLaboratoryRepository.findById(laboratoryId);

    	if (!optionalLaboratory.isPresent()) {
    	    throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Vitals not found for the provided ID.");
    	}

    	HealthCareLaboratory laboratory = optionalLaboratory.get();
    	String visitId = laboratory.getHealthCareVisitId();
    	String patientPartyId = laboratory.getPatient().getPartyId();

    	healthCareResultRepository.deleteByHealthCareLaboratoryId(laboratoryId);
    	healthCareLaboratoryRepository.delete(laboratory);
        // Log audit
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, laboratoryId);


        
        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
    	
    }
        
    
    
}
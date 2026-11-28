package com.health.settings.service;

import com.health.settings.dto.PatientIntakeRequestDto;
import com.health.settings.repository.PatientIntakeRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PatientIntakeService {

    private final PatientIntakeRepository repository;

    public Page<PatientIntakeRequestDto> getPatientIntakeRequests(
    		String doctorPartyId, 
    		String patientPartyId,
            String dateFilter,
            Date fromDate,
            Date toDate,
            Pageable pageable
    ) {
    	
    	String partyIdFrom = CurrentUserUtils.getGrandParentId();
		String dateFormat = CurrentUserUtils.getDateFormat();
    	
    	return repository.findPatientIntakeRequests(
        		partyIdFrom, 
        		Utils.isEmpty(doctorPartyId) ? null : doctorPartyId, 
        		Utils.isEmpty(patientPartyId) ? null : patientPartyId,
        		Utils.isEmpty(dateFilter) ? null : dateFilter, 
        		fromDate, 
        		toDate, 
        		pageable
        		).map(obj -> mapToIntakePatientDTO(obj, dateFormat));
    }
	
	private PatientIntakeRequestDto mapToIntakePatientDTO(Map<String, Object> row, String dateFormat) {
	    String doctorName   = Utils.getString(row.get("doctorName"));
	    String patientName  = Utils.getString(row.get("patientName"));
	    String userLoginId  = Utils.getString(row.get("userLoginId"));
	    String countryCode  = Utils.getString(row.get("countryCode"));
	    String mobileNumber = Utils.getString(row.get("mobileNumber"));
	    String gender       = Utils.getString(row.get("gender"));
	    String emailId      = Utils.getString(row.get("emailId"));
	    String description  = Utils.getString(row.get("description"));
	    String time  = Utils.getString(row.get("time"));

	    String date = null;
	    if (row.get("date") != null) {
	        date = Utils.convertDateToUserFormat(row.get("date").toString(), dateFormat, String.class) + " " + time;
	    }
	    
	    if (!Utils.isEmpty(gender)) {
	        if (gender.equals("F")) {
	            gender = "Female";
	        } else if (gender.equals("M")) {
	            gender = "Male";
	        } else if (gender.equals("O")) {
	            gender = "Others";
	        } else {
	            gender = null;
	        }
	    }

	    String phoneumber = Utils.isEmpty(mobileNumber) ? null : Utils.getFormatedPhoneNumber(mobileNumber, countryCode);
	    String age = Utils.isEmpty(row.get("birthDate")) ? "0" : Utils.calculateAge(((java.sql.Date) row.get("birthDate")).toLocalDate());

	    return new PatientIntakeRequestDto(
	    		doctorName, patientName, gender, phoneumber, description, age, emailId, date, userLoginId);
	}
}

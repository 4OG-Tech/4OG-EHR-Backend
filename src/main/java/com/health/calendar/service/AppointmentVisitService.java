package com.health.calendar.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.health.calendar.dto.AppointmentVisitDTO;
import com.health.calendar.repository.AppointmentVisitRepository;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j // For logging
public class AppointmentVisitService {

    private final AppointmentVisitRepository appointmentVisitRepository;

    public Page<AppointmentVisitDTO> searchVisits(
             String patientSearch, String doctorSearch, String dateFilter,String customFromDate,String customEndDate, int page, int size) {

        String partyIdFrom = CurrentUserUtils.getGrandParentId();
        Pageable pageable = PageRequest.of(page, size);
        LocalDate startDate = null;
        LocalDate endDate = null;
        String patientPartyId = cleanToNull(patientSearch);
        String doctorPartyId = cleanToNull(doctorSearch);
        
    	Map<String, Date> range = Utils.getDateRange(dateFilter, customFromDate, customEndDate);
    	Date startDateObj = range.get("startDate");
		Date endDateObj = range.get("endDate");
        startDate = (startDateObj == null) ? null : startDateObj.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	    endDate = (endDateObj == null) ? null : endDateObj.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        Page<AppointmentVisitDTO> result = appointmentVisitRepository.searchHealthCareVisits(
        		partyIdFrom,
        		patientPartyId,
        		doctorPartyId,
                startDate,
                endDate,
                pageable
        );
        String userDateFormat = CurrentUserUtils.getDateFormat();
        return result.map(dto -> {
            if (dto.getVisitDate() != null && userDateFormat != null) {
                String formattedDate = Utils.convertDateToUserFormat(
                        dto.getVisitDate(),
                        userDateFormat,
                        String.class
                );
                dto.setVisitDate(formattedDate);
            }
            return dto;
        });
    }
    
    //Helper Methods
    private LocalDate[] parseCustomDateRange(String fromDateStr, String toDateStr) {
		String dateFormat = CurrentUserUtils.getDateFormat();


        java.sql.Date fromDate = !Utils.isEmpty(fromDateStr)
                ? Utils.convertDateToSQLDateFormat(fromDateStr, dateFormat, java.sql.Date.class)
                : null;

        java.sql.Date toDate = !Utils.isEmpty(toDateStr)
                ? Utils.convertDateToSQLDateFormat(toDateStr, dateFormat, java.sql.Date.class)
                : null;

        if (Utils.isEmpty(fromDate) || Utils.isEmpty(toDate)) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Custom start date and end date cannot be null.");
        }

        return new LocalDate[] {
    	    fromDate != null ? fromDate.toLocalDate() : null,
    	    toDate != null ? toDate.toLocalDate() : null
    	};

    }

    private String cleanToNull(String input) {
        if (Utils.isEmpty(input)) return null;
        String cleaned = input.replaceAll("[^\\d]", "");
        return cleaned.isEmpty() ? null : cleaned;
    }

}

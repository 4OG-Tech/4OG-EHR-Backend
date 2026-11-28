package com.health.settings.service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.model.entity.PartyRelationship;
import com.health.model.entity.PatientSurveyForm;
import com.health.settings.dto.PatientFeedbackDTO;
import com.health.settings.repository.PatientFeedbackFormRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PatientFeedbackFormService {

	private final PatientFeedbackFormRepository patientFeedbackFormRepository;
	private final PartyRelationshipRepository partyRelationshipRepository;
	
	public Page<PatientFeedbackDTO> getFilteredSurveys(
            String search,
            String dateFilter,
            String fromDateStr,
            String thruDateStr,
            Pageable pageable
    ) {
        String partyIdFrom = CurrentUserUtils.getPartyId();
        Map<String, Date> range = Utils.getDateRange(dateFilter, fromDateStr, thruDateStr);
        LocalDateTime fromDate = !Utils.isEmpty(range.get("startDate")) ? Utils.dateToLocalDateTime(range.get("startDate")) : null;
        LocalDateTime toDate = !Utils.isEmpty(range.get("endDate")) ? Utils.dateToLocalDateTime(range.get("endDate")) : null;
        String sanitizedSearch = !Utils.isEmpty(search) ? search.replaceAll("[^a-zA-Z0-9 ]", "").trim() : null;

        Page<Object[]> rawResults = patientFeedbackFormRepository.findFeedbackListByFilters(
            partyIdFrom, sanitizedSearch, fromDate, toDate, pageable
        );

        List<PatientFeedbackDTO> feedbackList = rawResults.stream().map(obj -> {
            PatientFeedbackDTO dto = new PatientFeedbackDTO();
            setValues(dto, obj);
            return dto;
        }).toList();

        return new PageImpl<>(feedbackList, pageable, rawResults.getTotalElements());
    }
	
	public PatientFeedbackDTO getFeedbackDetail(String surveyId) {
		PatientFeedbackDTO feedback = new PatientFeedbackDTO();
		List<Object[]> objects = patientFeedbackFormRepository.findFeedbackDetailBySurveyId(surveyId);
		 if (!objects.isEmpty()) {
		    Object[] obj = objects.get(0);
		    setValues(feedback, obj);
		}
        return feedback;
	}
	
    /**
     * Save a new survey form
     */
    @Transactional
    public ResponseEntity<Map<String, String>> saveFeedbackForm(PatientFeedbackDTO dto) {
        try {

        	if(Utils.isEmpty(dto.getRating()) && Utils.isEmpty(dto.getCareQuality()) && Utils.isEmpty(dto.getCommunication())
        			&& Utils.isEmpty(dto.getConcernsAddressed()) && Utils.isEmpty(dto.getWaitTime()) && Utils.isEmpty(dto.getScheduling())
        			&& Utils.isEmpty(dto.getImprovement())) {
        		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "All fields are empty");
        	}

        	if(!Utils.isEmpty(dto.getRating())) {
        		switch (dto.getRating()) {
					case "1": {
						dto.setRating("Very Poor");
						break;
					}
					case "2": {
						dto.setRating("Poor");
						break;
					}
					case "3": {
						dto.setRating("Fair");
						break;
					}
					case "4": {
						dto.setRating("Good");
						break;
					}
					case "5": {
						dto.setRating("Excellent");
						break;
					}
					default:
						throw new IllegalArgumentException("Unexpected value: " + dto.getRating());
				}
        	}
        	
        	LocalDateTime currentTime = LocalDateTime.now();
        	String currentPartyId = CurrentUserUtils.getPartyId();

        	// Fetch existing PartyRelationship for the current user
        	PartyRelationship partyRelationship = partyRelationshipRepository.findFirstByPartyIdTo(currentPartyId)
        			.orElseThrow(() -> new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Party relationship not found for user"));

            PatientSurveyForm surveyForm = new PatientSurveyForm();
            surveyForm.setPartyRelationship(partyRelationship);
            surveyForm.setOverallExperience(dto.getRating());
            surveyForm.setQualityOfCare(dto.getCareQuality());
            surveyForm.setProviderCommunication(dto.getCommunication());
            surveyForm.setPortalCommunication(dto.getConcernsAddressed());
            surveyForm.setWaitTimeSatisfaction(dto.getWaitTime());
            surveyForm.setAppointmentScheduling(dto.getScheduling());
            surveyForm.setImprovementSuggestions(dto.getImprovement());
            surveyForm.setCreatedTime(currentTime);
            surveyForm.setUpdatedTime(currentTime);

            PatientSurveyForm saved = patientFeedbackFormRepository.save(surveyForm);

            log.info("Survey form saved successfully with ID: {}", saved.getSurveyId());
            return ResponseEntity.ok(Map.of(
                "message", "Thank you! Your feedback has been submitted successfully.",
                "surveyId", saved.getSurveyId().toString()
            ));
        } catch (GlobalException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error saving survey form", e);
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
        }
    }
    
    private void setValues(PatientFeedbackDTO dto, Object[] obj) {
        dto.setPatient(Utils.isEmpty(obj[0]) ? null : obj[0].toString());
        dto.setRating(Utils.isEmpty(obj[1]) ? null : obj[1].toString());
        dto.setCareQuality(Utils.isEmpty(obj[2]) ? null : obj[2].toString());
        dto.setConcernsAddressed(Utils.isEmpty(obj[3]) ? null : obj[3].toString());
        dto.setCommunication(Utils.isEmpty(obj[4]) ? null : obj[4].toString());
        dto.setScheduling(Utils.isEmpty(obj[5]) ? null : obj[5].toString());
        dto.setWaitTime(Utils.isEmpty(obj[6]) ? null : obj[6].toString());
        dto.setImprovement(Utils.isEmpty(obj[7]) ? null : obj[7].toString());
    	dto.setDate(Utils.isEmpty(obj[8]) ? null : obj[8].toString());
        dto.setSurveyId(Utils.isEmpty(obj[9]) ? null : Long.toString((Long)obj[9]));
    }		
}
package com.health.medicalrecord.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.health.medicalrecord.repository.HealthCareAlertRepository;
import com.health.medicalrecord.repository.HealthCareAllergyRepository;
import com.health.medicalrecord.repository.HealthCareCardiologyRepository;
import com.health.medicalrecord.repository.HealthCareClinicalHistoryRepository;
import com.health.medicalrecord.repository.HealthCareDeliveryRepository;
import com.health.medicalrecord.repository.HealthCareDentalRepository;
import com.health.medicalrecord.repository.HealthCareDermatologyRepository;
import com.health.medicalrecord.repository.HealthCareDiabetesRepository;
import com.health.medicalrecord.repository.HealthCareDirectivesRepository;
import com.health.medicalrecord.repository.HealthCareFamilyRepository;
import com.health.medicalrecord.repository.HealthCareGastroenterologyRepository;
import com.health.medicalrecord.repository.HealthCareGynecologyRepository;
import com.health.medicalrecord.repository.HealthCareLaboratoryRepository;
import com.health.medicalrecord.repository.HealthCareNeurologyRepository;
import com.health.medicalrecord.repository.HealthCareOncologyRepository;
import com.health.medicalrecord.repository.HealthCareOphthalmologyRepository;
import com.health.medicalrecord.repository.HealthCareOrthopedicsRepository;
import com.health.medicalrecord.repository.HealthCareOtalaryngologyRepository;
import com.health.medicalrecord.repository.HealthCarePediatricsRepository;
import com.health.medicalrecord.repository.HealthCarePhysicalExaminationRepository;
import com.health.medicalrecord.repository.HealthCarePhysiotherapyRepository;
import com.health.medicalrecord.repository.HealthCarePulmonologyRepository;
import com.health.medicalrecord.repository.HealthCareReferRepository;
import com.health.medicalrecord.repository.HealthCareResultsRepository;
import com.health.medicalrecord.repository.HealthCareSocialRepository;
import com.health.medicalrecord.repository.HealthCareUrologyRepository;
import com.health.medicalrecord.repository.HealthCareVaccineRepository;
import com.health.medicalrecord.repository.StatusRepository;

import java.util.List;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class HealthCareValidationService {
	
	private final HealthCareAllergyRepository healthCareAllergyRepository;
	private final HealthCareDeliveryRepository healthCareDeliveryRepository;
	private final HealthCareClinicalHistoryRepository healthCareClinicalHistoryRepository;
	private final HealthCareVaccineRepository healthCareVaccineRepository;
	private final HealthCarePhysicalExaminationRepository healthCarePhysicalExaminationRepository;
    private final HealthCareLaboratoryRepository healthCareLaboratoryRepository;
    private final HealthCareResultsRepository healthCareResultRepository;
    private final StatusRepository statusRepository;
    private final HealthCareFamilyRepository healthCareFamilyRepository;
    private final HealthCareSocialRepository healthCareSocialRepository;
    private final HealthCareDirectivesRepository healthCareDirectivesRepository;
    //private final CalendarRepository calendarRepository;
    private final HealthCareReferRepository healthCareReferRepository;
    private final HealthCareAlertRepository HealthCareAlertRepository;
    
    
    //specialty repositories 
    private final HealthCareCardiologyRepository healthCareCardiologyRepository;
    private final HealthCareDiabetesRepository healthCareDiabetesRepository;
    private final HealthCareOphthalmologyRepository healthCareOphthalmologyRepository;
    private final HealthCareOtalaryngologyRepository healthCareOtalaryngologyRepository;
    private final HealthCareNeurologyRepository healthCareNeurologyRepository;
    private final HealthCarePediatricsRepository healthCarePediatricsRepository;
    private final HealthCareDermatologyRepository healthCareDermatologyRepository;
    private final HealthCareOrthopedicsRepository healthCareOrthopedicsRepository;
    private final HealthCareDentalRepository healthCareDentalRepository;
    private final HealthCareGynecologyRepository healthCareGynecologyRepository;
    private final HealthCareOncologyRepository healthCareOncologyRepository;
    private final HealthCarePulmonologyRepository healthCarePulmonologyRepository;
    private final HealthCareGastroenterologyRepository healthcaregastroenterologyrepository;
    private final HealthCarePhysiotherapyRepository healthCarePhysiotherapyRepository;
    private final HealthCareUrologyRepository healthCareUrologyRepository;

    public boolean hasActiveRecords(String visitId) {
        List<Predicate<String>> checks = List.of(
        	healthCareAllergyRepository::existsByHealthCareVisit_HealthCareVisitId,
        	healthCareDeliveryRepository::existsByHealthCareVisitId,
        	healthCareClinicalHistoryRepository::existsByHealthCareVisitId,
        	healthCareVaccineRepository::existsByHealthCareVisitId,
        	healthCarePhysicalExaminationRepository::existsByHealthCareVisitId,
        	healthCareLaboratoryRepository::existsByHealthCareVisitId,
        	healthCareResultRepository::existsByHealthCareVisitId,
        	statusRepository::existsByHealthCareVisitId,
        	healthCareFamilyRepository::existsByHealthCareVisitId,
        	healthCareSocialRepository::existsByHealthCareVisitId,
        	healthCareDirectivesRepository::existsByHealthCareVisitId,
        	//calendarRepository::existsByHealthCareVisitId,
        	healthCareReferRepository::existsByHealthCareVisitId,
        	healthCareDermatologyRepository::existsByHealthCareVisitId,
        	healthCareCardiologyRepository::existsByHealthCareVisitId,
        	healthCareDiabetesRepository::existsByHealthCareVisitId,
        	healthCareOphthalmologyRepository::existsByHealthCareVisitId,
        	healthCareOtalaryngologyRepository::existsByHealthCareVisitId,
        	healthCareNeurologyRepository::existsByHealthCareVisitId,
        	healthCarePediatricsRepository::existsByHealthCareVisitId,
        	healthCareOrthopedicsRepository::existsByHealthCareVisitId,
        	healthCareDentalRepository::existsByHealthCareVisitId,
        	healthCareGynecologyRepository::existsByHealthCareVisitId,
        	healthCareOncologyRepository::existsByHealthCareVisitId,
        	healthCarePulmonologyRepository::existsByHealthCareVisitId,
        	healthCarePhysiotherapyRepository::existsByHealthCareVisitId,
        	healthcaregastroenterologyrepository::existsByHealthCareVisitId,
        	healthCareUrologyRepository::existsByHealthCareVisitId,
        	HealthCareAlertRepository::existsByHealthCareVisitId
        );

        return checks.stream()
                     .anyMatch(check -> check.test(visitId));
    }
}

package com.health.users.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.billing.repository.InvoiceRoleRepository;
import com.health.common.dto.ContactDTO;
import com.health.common.dto.PostalAddressRequestDTO;
import com.health.common.dto.ProfileImgDTO;
import com.health.common.dto.TelecomRequestDTO;
import com.health.common.repository.AuthorizationRepository;
import com.health.common.repository.AuxiliaryUserLoginRepository;
import com.health.common.repository.PartyCustomSpecialtyRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRepository;
import com.health.common.repository.PartyRoleRepository;
import com.health.common.repository.PartySpecialtyRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.MongoDBService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.repository.EprescribingFormRepository;
import com.health.external.repository.LabOrderFormRepository;
import com.health.model.entity.AuxiliaryUserLogin;
import com.health.model.entity.Doctor;
import com.health.model.entity.EprescribingForm;
import com.health.model.entity.InvoiceRole;
import com.health.model.entity.Party;
import com.health.model.entity.PartyCustomSpecialty;
import com.health.model.entity.PartyCustomSpecialtyIdCK;
import com.health.model.entity.PartyQual;
import com.health.model.entity.PartyRelationship;
import com.health.model.entity.PartyRelationshipType;
import com.health.model.entity.PartyRole;
import com.health.model.entity.PartySpecialty;
import com.health.model.entity.PartySpecialtyIdCK;
import com.health.model.entity.PartyType;
import com.health.model.entity.Person;
import com.health.model.entity.StatusItem;
import com.health.model.entity.UserLogin;
import com.health.model.entity.UserSetting;
import com.health.model.entity.UserSettingIdCK;
import com.health.patient.repository.PatientRepository;
import com.health.subscription.dto.NewUserSubscriptionRequestDto;
import com.health.subscription.service.SubscriptionService;
import com.health.users.dto.ListSpecialtyDTO;
import com.health.users.dto.ListUserDTO;
import com.health.users.dto.PrivilegesDTO;
import com.health.users.dto.UserDTO;
import com.health.users.dto.UserDetailsDTO;
import com.health.users.repository.DoctorRepository;
import com.health.users.repository.PartyQualRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.users.repository.UserLoginSecurityGroupRepository;
import com.health.users.repository.UserRepository;
import com.health.users.repository.UserRoleRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final CommonService commonService;
    private final SubscriptionService subscriptionService;
    private final MongoDBService mongoDBService;
    
    private final UserRepository userRepo;
    private final PatientRepository patientRepo;
    private final PersonRepository personRepository;
    private final PartyRepository partyRepo;
    private final PartyRoleRepository partyRoleRepo;
    private final PartyRelationshipRepository partyRelationshipRepo;
    private final UserLoginRepository userLoginRepo;
    private final UserSettingRepository userSettingRepo;
    private final PartySpecialtyRepository partySpecialtyRepository;
    private final PartyCustomSpecialtyRepository partyCustomSpecialtyRepository;
    private final AuxiliaryUserLoginRepository auxiliaryUserLoginRepository;
    private final DoctorRepository doctorRepository;
    private final PartyQualRepository partyQualRepository;
    private final UserLoginSecurityGroupRepository userLoginSecurityGroupRepo;
    private final AuthorizationRepository authorizationRepository;
    private final HealthCareAuditService auditService;
    private final EprescribingFormRepository eprescribingFormRepository;
    private final LabOrderFormRepository labOrderFormRepository;
    private final InvoiceRoleRepository invoiceRoleRepository;
    private final UserRoleRepository userRoleRepository;
    
    private static final String MODULE_NAME ="User";

    @PersistenceContext
    private EntityManager entityManager;
    
    public Page<ListUserDTO> getAllUserList(String partyId, String status, String search, Pageable pageable) {  
        String searchStr = search;
        if(!Utils.isEmpty(search)) {
            searchStr = search.replace("-", "");
        }
        return userRepo.findAllUsers(CurrentUserUtils.getGrandParentId(), status, searchStr, pageable)
                .map(this::mapToUserDTO);
    }

    @Transactional
    public ResponseEntity<Map<String, String>> saveUser(UserDTO userDTO) {
        
        String dateFormat = CurrentUserUtils.getDateFormat();
        String partyRoleType = CurrentUserUtils.getRole();
        String planName = CurrentUserUtils.getPlan();
        String parentPartyId = CurrentUserUtils.getPartyId();
        
        validateUserDTO(userDTO, planName);
        String partyId = commonService.getNextSequenceValue("partyId");
        Timestamp currentTimestamp = Utils.getSQLTimestamp();
        
        String role = userDTO.getRole();
        
        // Create and save Party
        Party party = new Party();
        party.setPartyId(partyId);
        PartyType partyType = new PartyType();
        partyType.setPartyTypeId("PERSON");
        party.setPartyType(partyType);
        party.setCreatedDate(currentTimestamp);
        party.setReminderEmailStatus("Y");
        StatusItem status = new StatusItem();
        status.setStatusId(AppConstants.PARTY_PENDING);
        party.setStatus(status);
        partyRepo.save(party);
        
        // Create and save PartyRole
        PartyRole partyRole = new PartyRole();
        partyRole.setPartyId(partyId);
        partyRole.setRoleTypeId(role);
        partyRoleRepo.save(partyRole);
        
        // Create and save PartyRelationship
        PartyRelationship partyRelationship = new PartyRelationship();
        partyRelationship.setPartyIdFrom(parentPartyId);
        partyRelationship.setRoleTypeIdFrom(partyRoleType);
        partyRelationship.setPartyIdTo(partyId);
        partyRelationship.setRoleTypeIdTo(role);
        partyRelationship.setFromDate(currentTimestamp);
        StatusItem statusItem = new StatusItem();
        statusItem.setStatusId(AppConstants.PARTY_ACTIVATED);
        partyRelationship.setStatus(statusItem);
        PartyRelationshipType partyRelationshipType = new PartyRelationshipType();
        partyRelationshipType.setPartyRelationshipTypeId("GROUP_ROLLUP");
        partyRelationship.setRelationshipType(partyRelationshipType);
        partyRelationshipRepo.save(partyRelationship);
        
        // Extract phone details
//        Map<String, String> phoneDetails = Utils.getPhoneNumberDetails(userDTO.getCountryCode() + userDTO.getPhone(), userDTO.getMobileCountryCode());
        
        // Create and save UserLogin
        UserLogin userLogin = new UserLogin();
        Party partyObj = new Party();
        partyObj.setPartyId(partyId);
        userLogin.setParty(partyObj);
        userLogin.setUserLoginId(Set.of(AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(role) ? partyId : userDTO.getEmail());
//        userLogin.setPrimaryPhone(phoneDetails.get("countryCode") + phoneDetails.get("nationalNumber"));
//        userLogin.setMobileNumber(phoneDetails.get("nationalNumber"));
//        userLogin.setCountryCode(phoneDetails.get("countryCode"));
        userLogin.setPrimaryPhone(userDTO.getCountryCode() + userDTO.getPhone());
        userLogin.setMobileNumber(userDTO.getPhone());
        userLogin.setCountryCode(userDTO.getCountryCode());
        userLogin.setMobileCountryCode(patientRepo.findCountryCodeByCode(userDTO.getMobileCountryCode()));
        userLogin.setIsSystem("1");
        userLoginRepo.save(userLogin);
        
        // Create and save Person
        Person person = new Person();
        person.setPartyId(partyId);
        person.setFirstName(userDTO.getFirstName());
        person.setLastName(userDTO.getLastName());
        person.setPersonalTitle(userDTO.getTitle());
        person.setReminderSmsInterval(personRepository.findSmsReminder(CurrentUserUtils.getParentId()));
        person.setTextNotifications(personRepository.findSmsNotification(CurrentUserUtils.getParentId()));
        person.setReminderEmailInterval(personRepository.findEmailReminder(CurrentUserUtils.getParentId()));
        person.setMemberId(partyId);
        person.setEmailNotifications(personRepository.findEmailNotification(CurrentUserUtils.getParentId()));
        personRepository.save(person);
        
        if(Set.of(AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(role)) {
            
            if(!userSettingRepo.existsById(new UserSettingIdCK(userDTO.getEmail(), "date-format"))) {
                setUserSettings(dateFormat, userDTO.getEmail(), partyId);
            }
            
            AuxiliaryUserLogin auxiliaryUserLogin = new AuxiliaryUserLogin(); 
            if(role.equalsIgnoreCase(AppConstants.LAB_ROLE)) {
                auxiliaryUserLogin.setAuxiliaryUserName(userDTO.getLabName());
                auxiliaryUserLogin.setIsLabUser("Y");
            } else if(role.equalsIgnoreCase(AppConstants.PHARMACY_ROLE)) {
                auxiliaryUserLogin.setAuxiliaryUserName(userDTO.getPharmacyName());
                auxiliaryUserLogin.setIsPharmacyUser("Y");
            }
            auxiliaryUserLogin.setUserStatus(AppConstants.AUXILIARY_INVITED);
            Party partyIdObj = new Party();
            partyIdObj.setPartyId(partyId);
            auxiliaryUserLogin.setParty(partyIdObj);
            Party parentIdObj = new Party();
            parentIdObj.setPartyId(parentPartyId);
            auxiliaryUserLogin.setParentParty(parentIdObj);
            auxiliaryUserLogin.setUserLoginId(userDTO.getEmail());
            auxiliaryUserLoginRepository.save(auxiliaryUserLogin);
        } else {
            setUserSettings(dateFormat, userDTO.getEmail(), partyId);
        }
        
        if(role.equalsIgnoreCase(AppConstants.DOCTOR_ROLE) && !CurrentUserUtils.getPlan().toLowerCase().contains("basic")) {
            addSpecialityForDoctor(userDTO, partyId);
        }
        
        if(Set.of(AppConstants.DOCTOR_ROLE, AppConstants.ADMIN_ROLE).contains(role)) {
            Doctor doctor = new Doctor();
            doctor.setPartyId(partyId);
            doctorRepository.save(doctor);
            PartyQual partyQual = new PartyQual();
            partyQual.setPartyId(partyId);
            partyQual.setPartyQualTypeId("DEGREE");
            partyQual.setFromDate(currentTimestamp);
            partyQualRepository.save(partyQual);
        }
        
        if (Set.of(AppConstants.USER_ROLE, AppConstants.DOCTOR_ROLE, AppConstants.ADMIN_ROLE).contains(role)) {
            NewUserSubscriptionRequestDto request = new NewUserSubscriptionRequestDto();
            request.setPartyId(parentPartyId);
            List<String> partyList = new ArrayList<>();
            partyList.add(partyId);
            request.setPartyIdList(partyList);
            subscriptionService.createUserSubscription(request);
        }
        
        // Unused tables for now
        // USER_LOGIN_SECURITY_GROUP - to generate the group id for every user
        // SECURITY_GROUP_PERMISSION - to map group id and privileges - have to remove
        
        //Send mail
        String userName = userDTO.getFirstName() + " " + userDTO.getLastName();
        if(Set.of(AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(role)) {
            handleAuxiliaryUsers(userDTO, userName, partyId, parentPartyId, role);
        } else {
            commonService.triggerUserActivationMail(parentPartyId, partyId, userDTO.getEmail(), "USER_CREATE", userName);
        }
        
        String userFullName =  Utils.formatFullName(userDTO.getFirstName(),userDTO.getLastName(),userDTO.getTitle());      
        String description ="A new "+ Utils.formatedRoleName(role) +" "+userFullName+" has been Created. KDID (" + partyId + ")" ;
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Create", partyId,partyId, description);
        return ResponseEntity.ok(Map.of("message", "User Created Successfully", "UserId", partyId));
    }
    
    private void validateUserDTO(UserDTO userDTO, String planName) {
        String roleName = userDTO.getRole();
        String partyId = CurrentUserUtils.getGrandParentId();
        Utils.validateFirstName(userDTO.getFirstName());
        Utils.validateLastName(userDTO.getLastName());
        Utils.validateRole(roleName);
        Utils.validateEmail(userDTO.getEmail());
        if (Set.of(AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(roleName)) {
            complementaryUserValidation(planName, roleName, partyId);
            validateLabOrPharmacyUser(userDTO, roleName);
            if (auxiliaryUserLoginRepository.existsByUserLoginIdAndParentPartyId(userDTO.getEmail(), partyId))
                throw new GlobalException(ResponseMessage.EMAIL_ALREADY_EXISTS);
        } else {
            if(Set.of(AppConstants.FRONT_OFFICE_ROLE).contains(roleName)) {
                complementaryUserValidation(planName, roleName, partyId);
            }
            if (userLoginRepo.existsByUserLoginId(userDTO.getEmail())) {
                throw new GlobalException(ResponseMessage.EMAIL_ALREADY_EXISTS);
            } else {
                if(auxiliaryUserLoginRepository.existsByUserLoginId(userDTO.getEmail()))
                    throw new GlobalException(ResponseMessage.EMAIL_ALREADY_EXISTS);
            }
        }
//        String phoneNumber = Utils.validPhoneNumber(userDTO.getPhone(), userDTO.getMobileCountryCode());
        String phoneNumber = userDTO.getPhone().replace("+", "");
        if (userLoginRepo.existsByPrimaryNumber(phoneNumber))
            throw new GlobalException(ResponseMessage.MOBILE_NUMBER_ALREADY_EXIST);
        if (AppConstants.DOCTOR_ROLE.equalsIgnoreCase(roleName) && Utils.isEmpty(userDTO.getSpecialityName()) && !CurrentUserUtils.getPlan().toLowerCase().contains("basic"))
            throw new GlobalException(ResponseMessage.INVALID_SPECIALTY);
    }

    private void validateLabOrPharmacyUser(UserDTO userDTO, String roleName) {
        if ("LAB-USER".equalsIgnoreCase(roleName) && Utils.isEmpty(userDTO.getLabName()))
            throw new GlobalException(ResponseMessage.INVALID_LAB_NAME);
        if ("PHARMACY-USER".equalsIgnoreCase(roleName) && Utils.isEmpty(userDTO.getPharmacyName()))
            throw new GlobalException(ResponseMessage.INVALID_PHARMACY_NAME);
    }

    
    private void addSpecialityForDoctor(UserDTO userDTO, String doctorPartyId) {
        if("true".equals(userDTO.getIsCustomSpeciality())) {
            if(!partyCustomSpecialtyRepository.existsBySpecialtyName(doctorPartyId)) {
                PartyCustomSpecialty partyCustomSpecialty = new PartyCustomSpecialty();
                partyCustomSpecialty.setId(new PartyCustomSpecialtyIdCK(doctorPartyId, "CUSTOM1"));
                partyCustomSpecialty.setSpecialtyName(userDTO.getSpecialityName());
                partyCustomSpecialty.setSpecialtyTypeId("HEALTH-CARE");
                partyCustomSpecialtyRepository.save(partyCustomSpecialty);
            }
        } else {
            if(!partySpecialtyRepository.existsByPartyIdAndSpecialtyId(doctorPartyId, userDTO.getSpecialityId())) {
                PartySpecialty partySpecialty = new PartySpecialty();
                partySpecialty.setId(new PartySpecialtyIdCK(doctorPartyId, userDTO.getSpecialityId()));
                partySpecialtyRepository.save(partySpecialty);
            }
        }
    }
    
    private ListUserDTO mapToUserDTO(Object[] obj) {
        String partyId = Utils.isEmpty(obj[0]) ? null : obj[0].toString();
        String fullName = Utils.isEmpty(obj[1]) ? null : obj[1].toString();
        String role = switch (Utils.isEmpty(obj[2]) ? null : obj[2].toString()) {
            case "Hospital User" -> "Standard User";
            case "Administrator" -> "Admin";
            default -> (Utils.isEmpty(obj[2]) ? null : obj[2].toString());
        };
        
        Optional<EprescribingForm> optionalForm = eprescribingFormRepository.findByPartyId(partyId);
           String eprescribingFormStatus = "";
           if (optionalForm.isPresent()) {
               EprescribingForm form = optionalForm.get();
               eprescribingFormStatus = form.getEPrescribingStatus();
           } else {
               eprescribingFormStatus = "";
           }
           
           //E-Lab Form Status
           String statusFromDb = labOrderFormRepository.findLabOrderStatusByPartyIdTo(partyId);
           String eLabFormStatus = Utils.isEmpty(statusFromDb) ? "" : statusFromDb;
        
        return new ListUserDTO(partyId, fullName, role, eprescribingFormStatus,eLabFormStatus);
    }
    
    private void complementaryUserValidation(String planName, String roleName, String partyId) {
        if (Utils.isEmpty(planName)) 
            throw new GlobalException(ResponseMessage.INVALID_SUBSCRIPTION);
        String plan = Utils.formatSubscriptionPlan(planName);
        if(!plan.equals("ENTERPRISE")) {
            int userCount = userRepo.findUserCountByRole(partyId, roleName);
            int comUserCount = userRepo.findComplimentaryUsersCountByPlanName(plan);
            if (userCount >= comUserCount) {
                throw new GlobalException(ResponseMessage.EXCEED_COMPLIMENTARY_USER, Utils.uppercaseToTitleCase(plan) + " plan supports "+ comUserCount +" "+ Utils.uppercaseToTitleCase(roleName.replace("-", " ")) +". Upgrade for more.");
            }
        }
    }
    
     public UserDetailsDTO getUserInfo(String partyId) {    
         
        UserDetailsDTO userDetails;
        if (partyRelationshipRepo.existsByPartyId(partyId)) {
           userDetails = userRepo.findHospitalDetailsByPartyId(partyId);
           List<ContactDTO> contactDetails = commonService.getAddressAndSecondaryPhone(partyId);
           if (userDetails != null) {
                userDetails.setContactDetails(contactDetails);
            }
        }else {
            userDetails = userRepo.findUserDetailsByPartyId(partyId);
            String partyIdFrom = partyRelationshipRepo.findPartyIdFromByPartyId(partyId);
            List<ContactDTO> contactDetails = commonService.getAddressAndSecondaryPhone(partyIdFrom);
               if (userDetails != null) {
                    userDetails.setContactDetails(contactDetails);
                }
        }
        
        if (userDetails != null) {
            List<String> defaultSpecialties = userRepo.findSpecialtyNamesByPartyId(partyId);
            List<String> customSpecialties = userRepo.findCustomSpecialtyNamesByPartyId(partyId);

            List<String> allSpecialties = new ArrayList<>();
            allSpecialties.addAll(defaultSpecialties);
            allSpecialties.addAll(customSpecialties);
            
            userDetails.setSpecialtyNames(allSpecialties);
        }
        
        ProfileImgDTO imageResponse = mongoDBService.getImageById("healthProfileImage", partyId,140,140);
        if(!Utils.isEmpty(imageResponse)) {
            userDetails.setProfileImage(imageResponse);
        }
        
        userDetails.setPrivileges(setUserPrivileges(partyId));
        userDetails.setRoleTypeId(partyRoleRepo.findRoleByPartyIdAdjustedRole(partyId));
        return userDetails;
            
     }
     
     @Transactional
     public ResponseEntity<?> updateUserDetails(String partyId, UserDetailsDTO userDetailsDTO) {

            Optional<Person> personOpt = personRepository.findById(partyId);
            if (!personOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "User with partyId " + partyId + " not found."));
            }

            Person person = personOpt.get();
            person.setFirstName(userDetailsDTO.getFirstName());
            person.setLastName(userDetailsDTO.getLastName());
            person.setPersonalTitle(userDetailsDTO.getPersonalTitle());
            person.setGender(userDetailsDTO.getGender());
            person.setNpiNumber(userDetailsDTO.getNpiNumber());
            personRepository.save(person); // Save updated person details

            boolean isFreeUser = auxiliaryUserLoginRepository.existsByUserLoginId(userDetailsDTO.getUserLoginId());
            if(!isFreeUser) {
                if (!userLoginRepo.existsByUserLoginId(userDetailsDTO.getUserLoginId())) {
                    // Fetch the existing userLogin by partyId
                    Optional<UserLogin> optionalUserLogin = userLoginRepo.findByPartyId(partyId);
                    // Check if the user exists
                    if (optionalUserLogin.isEmpty()) {
                        throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"UserLogin not found for the given partyId: " + partyId);
                    }
                    String oldEmail = optionalUserLogin.get().getUserLoginId();
                    String newEmail = userDetailsDTO.getUserLoginId();
                    if(!newEmail.equals("") && !oldEmail.equalsIgnoreCase(newEmail)) {
                        userLoginRepo.updateUserLoginIdByPartyId(newEmail, partyId);
                        userLoginRepo.updateUserSetting(newEmail, partyId);
                        userLoginSecurityGroupRepo.updateUserLoginIdByUserLoginId(newEmail, oldEmail);
                    }
                }
            }
            
            if(!userLoginRepo.existsByMobileNumberAndCountryCode(userDetailsDTO.getCountryCode().replace("+", ""), userDetailsDTO.getMobileNumber())) {
                Optional<UserLogin> userLoginOptional = userLoginRepo.findByPartyId(partyId);
                if (userLoginOptional.isPresent()) {
                    UserLogin userLogin = userLoginOptional.get(); 
                    userLogin.setCountryCode(userDetailsDTO.getCountryCode().replace("+", ""));
                    userLogin.setMobileNumber(userDetailsDTO.getMobileNumber());
                    userLogin.setPrimaryPhone(userDetailsDTO.getCountryCode().replace("+", "") + userDetailsDTO.getMobileNumber());
                    userLoginRepo.save(userLogin); 
                }
            }

            doctorRepository.findById(partyId).ifPresent(doctor -> {
                doctor.setLicenseNumber(userDetailsDTO.getLicenseNumber());
                doctorRepository.save(doctor);
            });

            partyQualRepository.findById(partyId).ifPresent(partyQual -> {
                partyQual.setQualificationDesc(userDetailsDTO.getQualificationDesc());
                partyQualRepository.save(partyQual);
            });
            
            partySpecialtyRepository.deleteByIdPartyId(partyId);
            partyCustomSpecialtyRepository.deleteByIdPartyId(partyId);

            if (userDetailsDTO.getSpecialtyNames() != null && !userDetailsDTO.getSpecialtyNames().isEmpty()) {
                List<String> inputSpecialtyIds = userDetailsDTO.getSpecialtyNames();

                // 1. Fetch all valid specialty IDs from the Specialty table
                List<String> validSpecialtyIds = partySpecialtyRepository.findAllSpecialty()
                        .stream()
                        .map(ListSpecialtyDTO::getSpecialtyId)
                        .collect(Collectors.toList());
                
                // 2. Classify input specialties into valid and custom
                List<String> validIdsToInsert = inputSpecialtyIds.stream()
                    .filter(validSpecialtyIds::contains)
                    .collect(Collectors.toList());

                List<String> customIdsToInsert = inputSpecialtyIds.stream()
                    .filter(id -> !validSpecialtyIds.contains(id))
                    .collect(Collectors.toList());

                // 3. Save valid specialties
                List<PartySpecialty> specialties = validIdsToInsert.stream()
                    .map(specialtyId -> {                       
                        PartySpecialtyIdCK id = new PartySpecialtyIdCK(partyId, specialtyId);
                        PartySpecialty partySpecialty = new PartySpecialty();
                        partySpecialty.setId(id);
                        return partySpecialty;
                    })
                    .collect(Collectors.toList());

                partySpecialtyRepository.saveAll(specialties);
                
                // 4. Save custom specialites
                List<PartyCustomSpecialty> customSpecialties = new ArrayList<>();
                int counter = 1;
                for (String specialtyName : customIdsToInsert) {
                    String generatedSpecialtyId = "CUSTOM" + counter++;

                    PartyCustomSpecialty partyCustomSpecialty = new PartyCustomSpecialty();
                    PartyCustomSpecialtyIdCK id = new PartyCustomSpecialtyIdCK(partyId, generatedSpecialtyId);
                    partyCustomSpecialty.setId(id);
                    partyCustomSpecialty.setSpecialtyTypeId("HEALTH-CARE");
                    partyCustomSpecialty.setSpecialtyName(specialtyName);
                    customSpecialties.add(partyCustomSpecialty);
                }

                partyCustomSpecialtyRepository.saveAll(customSpecialties);
            }

            if (userDetailsDTO.getContactDetails() != null) {
                updateContactInformation(partyId, userDetailsDTO.getContactDetails());
            }
            
            if (userDetailsDTO.getContactDetails() != null && !userDetailsDTO.getContactDetails().isEmpty()) {
                updateContactInformation(partyId, userDetailsDTO.getContactDetails());

                // Extract first contactDetail (assuming one secondary mobile per user)
                ContactDTO contactDTO = userDetailsDTO.getContactDetails().get(0);

                if (contactDTO.getSecondaryMobile() != null && contactDTO.getCountryCode() != null) {
                    updateSecondaryMobiles(partyId, contactDTO);
                }
            }

            if(!Utils.isEmpty(userDetailsDTO.getAuxiliaryUserName())) {
                auxiliaryUserLoginRepository.findByPartyId(partyId).ifPresent(auxi -> {
                    auxi.setAuxiliaryUserName(userDetailsDTO.getAuxiliaryUserName());
                    auxiliaryUserLoginRepository.save(auxi);
                });
            }
            
            // Allowed roles
            String role = userDetailsDTO.getRoleTypeId();
            // Check current roles of user
            String oldRoles = partyRoleRepo.findRoleByPartyIdAdjustedRole(partyId);

            if ( !Utils.isEmpty(oldRoles) && !oldRoles.contains(role)) {
                changeUserRole(partyId, role);
            }
            
            String description = "User Profile edited. KDID ("+ partyId + ")";
            auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", partyId,partyId, description);

            return ResponseEntity.ok(getUserInfo(partyId));
        }
     
     private void updateContactInformation(String partyId, List<ContactDTO> contactDtoList) {
            if (contactDtoList == null || contactDtoList.isEmpty()) {
                return; // No contact information to update
            }
            
            for (ContactDTO contact : contactDtoList) {
                PostalAddressRequestDTO postalAddressRequestDTO = new PostalAddressRequestDTO();
                postalAddressRequestDTO.setPartyId(partyId);
                postalAddressRequestDTO.setAddress1(contact.getAddress1());
                postalAddressRequestDTO.setAddress2(contact.getAddress2());
                postalAddressRequestDTO.setCity(contact.getCity());
                postalAddressRequestDTO.setPostalCode(contact.getPostalCode());
                postalAddressRequestDTO.setCountryGeoId(contact.getCountryGeoId());
                postalAddressRequestDTO.setStateProvinceGeoId(contact.getStateProvinceGeoId());
                postalAddressRequestDTO.setContinentName(contact.getCountryGeoId()); // Assuming country as continent
    
                commonService.savePostalAddress(postalAddressRequestDTO);
            }
        }

    private void updateSecondaryMobiles(String partyId, ContactDTO contactDTO) {
        
            TelecomRequestDTO telecomRequestDTO = new TelecomRequestDTO();
            telecomRequestDTO.setPartyId(partyId);
            telecomRequestDTO.setCountryCode(contactDTO.getCountryCode().replace("+", ""));
            telecomRequestDTO.setMobileNumber(contactDTO.getSecondaryMobile());
            telecomRequestDTO.setContactNumber(contactDTO.getCountryCode().replace("+", "")+contactDTO.getSecondaryMobile());
            commonService.saveTeleComNumber(telecomRequestDTO);
    }

    private boolean isExistingAuxiliaryUser(String email) {
        return (auxiliaryUserLoginRepository.findCountOfSameAuxiliaryUserByEmail(email) > 1);
    }
    
    public ResponseEntity<Map<String, Object>> verifyExistingAuxiliaryUser(String email, String role) {
        String isAuxiliaryUserexist = "isAuxiliaryUserexist";
        if(Utils.isEmpty(email) || !Set.of(AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(role))
            return ResponseEntity.ok(Map.of(isAuxiliaryUserexist, false));

        List<Object[]> userDetails = auxiliaryUserLoginRepository.findUserNameAndRoleByUserLoginId(email);

        if (userDetails.isEmpty())
            return ResponseEntity.ok(Map.of(isAuxiliaryUserexist, false));

        Object[] result = userDetails.get(0);
        String userName = (String) result[0];
        String userRole = (String) result[1];

        if (!role.equalsIgnoreCase(userRole))
            throw new GlobalException(ResponseMessage.USER_ALREADY_EXISTS);

        return ResponseEntity.ok(Map.of(isAuxiliaryUserexist, true, "userName", userName));
    }

    private List<PrivilegesDTO> setUserPrivileges(String partyId) {
        List<String> actions = List.of("CREATE", "VIEW", "EDIT", "DELETE");
        List<String> resources = List.of("PATIENT", "APPOINTMENT", "MESSAGE", "HEALTH_RECORD", "BILLING", "HOSPITAL");

        String userPlan = Utils.formatSubscriptionPlan(CurrentUserUtils.getPlan());
        String userRole = partyRoleRepo.findRoleByPartyIdAdjustedRole(partyId).replace("-", "_");       

        boolean isOwner = AppConstants.OWNER_ROLES.stream()
            .map(role -> role.replace("-", "_"))
            .anyMatch(role -> role.equalsIgnoreCase(userRole));

        if (isOwner) {
            return actions.stream().map(action -> {
                PrivilegesDTO dto = new PrivilegesDTO();
                dto.setAction(Utils.uppercaseToTitleCase(action));
                dto.setPatient(true);
                dto.setAppointments(true);
                dto.setMessages(true);
                dto.setHealthRecords(true);
                dto.setBilling(true);
                dto.setManageSettings(true);
                return dto;
            }).toList();
        }

        
        Map<String, Boolean> accessMap = resources.stream()
            .flatMap(resource -> actions.stream()
                .map(action -> Map.entry(action + "_" + resource,
                    authorizationRepository.checkAccess(resource.equals("HOSPITAL") ?  action + "_" + resource + "%" : action + "_" + resource, userPlan, userRole) == 1)))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        resources.forEach(resource -> {
            if (Boolean.TRUE.equals(accessMap.get("EDIT_" + resource))) {
                accessMap.put("CREATE_" + resource, true);
            }
        });

        return actions.stream().map(action -> {
            PrivilegesDTO dto = new PrivilegesDTO();
            dto.setAction(Utils.uppercaseToTitleCase(action));

            resources.forEach(resource -> {
                boolean access = accessMap.getOrDefault(action + "_" + resource, false);
                switch (resource) {
                    case "PATIENT": dto.setPatient(access); break;
                    case "APPOINTMENT": dto.setAppointments(access); break;
                    case "MESSAGE": dto.setMessages(access); break;
                    case "HEALTH_RECORD": dto.setHealthRecords(access); break;
                    case "BILLING": dto.setBilling(access); break;
                    case "HOSPITAL": dto.setManageSettings(access); break;
                    default : break;
                }
            });

            return dto;
        }).toList();
    }
    
    private void handleAuxiliaryUsers(UserDTO userDTO, String userName, String partyId, String parentPartyId, String role) {
        if(isExistingAuxiliaryUser(userDTO.getEmail())) {
            List<AuxiliaryUserLogin> auxiUsers = auxiliaryUserLoginRepository.findByUserLoginId(userDTO.getEmail());
            AuxiliaryUserLogin acceptedUser = auxiUsers.stream()
                    .filter(auxiliaryUser -> "ACCEPTED".equalsIgnoreCase(auxiliaryUser.getUserStatus()))
                    .findFirst()
                    .orElse(null);
            for (AuxiliaryUserLogin auxiliaryUser : auxiUsers) {
                String userStatus = auxiliaryUser.getUserStatus();
                if(auxiliaryUser.getParty().getPartyId().equals(partyId)) {
                    if(acceptedUser != null) {
                        String oldPassword = userRepo.findAuxiliaryUserOldPasswordByEmail(acceptedUser.getParty().getPartyId());
                        userLoginRepo.findByUserLoginId(partyId).ifPresent(userLogin -> {
                            userLogin.setCurrentPassword(oldPassword);
                            userLoginRepo.save(userLogin);
                        });
                        partyRepo.findById(partyId).ifPresent(party -> {
                            StatusItem statusItem = new StatusItem();
                            statusItem.setStatusId(AppConstants.PARTY_ACTIVATED);
                            party.setStatus(statusItem);
                            partyRepo.save(party);
                        });
                    }
                } else {
                    if(AppConstants.AUXILIARY_ACCEPTED.equalsIgnoreCase(userStatus)) {
                        commonService.sendAuxiliaryInviteMail(parentPartyId, partyId, userDTO.getEmail(), role, userName);
                    }
                }
            }
            AuxiliaryUserLogin currentUser = auxiUsers.stream()
                    .filter(auxiliaryUser -> partyId.equalsIgnoreCase(auxiliaryUser.getParty().getPartyId()))
                    .findFirst()
                    .orElse(null);
            if(currentUser != null && AppConstants.AUXILIARY_INVITED.equalsIgnoreCase(currentUser.getUserStatus())) {
                commonService.triggerUserActivationMail(parentPartyId, partyId, userDTO.getEmail(), "COM_USER_CREATE", userName);
            }
        } else {
            commonService.triggerUserActivationMail(parentPartyId, partyId, userDTO.getEmail(), "COM_USER_CREATE", userName);
        }
    }
    
    private void setUserSettings(String dateFormat, String email, String partyId) {
        List<String[]> userSettings = List.of(
                new String[]{"date-format", dateFormat},
                new String[]{"familyHealth", "1"},
                new String[]{"socialHabit", "1"},
                new String[]{"allergy", "1"},
                new String[]{"vaccine", "1"},
                new String[]{"inpatient", "1"},
                new String[]{"attachFile", "1"},
                new String[]{"maximumPageSize", "20"},
                new String[]{"heightUnit", "cm"},
                new String[]{"weightUnit", "kg"},
                new String[]{"temperatureUnit", "F"}
            );
        
        List<UserSetting> userSettingsList = new ArrayList<>();
        for (String[] setting : userSettings) {
            UserSetting userSetting = new UserSetting();
            userSetting.setId(new UserSettingIdCK(email, setting[0]));
            userSetting.setPartyId(partyId);
            userSetting.setValue1(setting[1]);
            userSetting.setValue2("");
            userSettingsList.add(userSetting);
        }
        userSettingRepo.saveAll(userSettingsList);
    }
    
    @Transactional
    public void changeUserRole(String partyId, String role) {

        Set<String> VALID_ROLES = Set.of(AppConstants.DOCTOR_ROLE, AppConstants.USER_ROLE);

        if (!VALID_ROLES.contains(role)) {
            throw new GlobalException(ResponseMessage.INVALID_ROLE, "Invalid role. Allowed values: User, Doctor.");
        }

        // === Handle Doctor and PartyQual ===
        if (AppConstants.DOCTOR_ROLE.equals(role)) {
            doctorRepository.findById(partyId).orElseGet(() -> {
                Doctor newDoctor = new Doctor();
                newDoctor.setPartyId(partyId);
                return doctorRepository.save(newDoctor);
            });

            partyQualRepository.findById(partyId).orElseGet(() -> {
                PartyQual newQual = new PartyQual();
                newQual.setPartyId(partyId);
                newQual.setPartyQualTypeId("DEGREE");
                newQual.setFromDate(Utils.getSQLTimestamp());
                return partyQualRepository.save(newQual);
            });
        } else {
            doctorRepository.findById(partyId).ifPresent(doctorRepository::delete);
            partyQualRepository.findById(partyId).ifPresent(partyQualRepository::delete);
        }

        // === Get old role for updates ===
        String oldRole = partyRoleRepo.findRoleTypeIdsByPartyId(partyId);
        if (oldRole == null) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "No existing role found for the user.");
        }

        // === Update PartyRole entry ===
        PartyRole partyRole = new PartyRole();
        partyRole.setPartyId(partyId);
        partyRole.setRoleTypeId(role);
        partyRoleRepo.save(partyRole);

        // === Update PartyRelationship (partyIdTo) ===
        List<PartyRelationship> partyToList = partyRelationshipRepo.findPartyRelationshipByPartyIdTo(partyId, oldRole);
        List<PartyRelationship> newPartyToList = new ArrayList<>();
        for (PartyRelationship pr : partyToList) {
            PartyRelationship newPr = new PartyRelationship();
            newPr.setPartyIdFrom(pr.getPartyIdFrom());
            newPr.setPartyIdTo(pr.getPartyIdTo());
            newPr.setRoleTypeIdFrom(pr.getRoleTypeIdFrom());
            newPr.setRoleTypeIdTo(role); // updated role
            newPr.setFromDate(pr.getFromDate());
            newPr.setThruDate(pr.getThruDate());
            newPr.setRelationshipName(pr.getRelationshipName());
            newPr.setPermissionsEnumId(pr.getPermissionsEnumId());
            newPr.setPositionTitle(pr.getPositionTitle());
            newPr.setComments(pr.getComments());
            newPr.setRelationshipType(pr.getRelationshipType());
            newPr.setStatus(pr.getStatus());
            newPr.setSecurityGroup(pr.getSecurityGroup());
            newPartyToList.add(newPr);
        }
        partyRelationshipRepo.saveAll(newPartyToList);
        partyRelationshipRepo.deleteAll(partyToList); // remove old entries

        // === Update PartyRelationship (partyIdFrom) ===
        List<PartyRelationship> partyFromList = partyRelationshipRepo.findPartyRelationshipByPartyIdFrom(partyId, oldRole);
        List<PartyRelationship> newPartyFromList = new ArrayList<>();
        for (PartyRelationship pr : partyFromList) {
            PartyRelationship newPr = new PartyRelationship();
            newPr.setPartyIdFrom(pr.getPartyIdFrom());
            newPr.setPartyIdTo(pr.getPartyIdTo());
            newPr.setRoleTypeIdFrom(role); // updated role
            newPr.setRoleTypeIdTo(pr.getRoleTypeIdTo());
            newPr.setFromDate(pr.getFromDate());
            newPr.setThruDate(pr.getThruDate());
            newPr.setRelationshipName(pr.getRelationshipName());
            newPr.setPermissionsEnumId(pr.getPermissionsEnumId());
            newPr.setPositionTitle(pr.getPositionTitle());
            newPr.setComments(pr.getComments());
            newPr.setRelationshipType(pr.getRelationshipType());
            newPr.setStatus(pr.getStatus());
            newPr.setSecurityGroup(pr.getSecurityGroup());
            newPartyFromList.add(newPr);
        }
        partyRelationshipRepo.saveAll(newPartyFromList);
        partyRelationshipRepo.deleteAll(partyFromList);

        // === Update InvoiceRole ===
        List<InvoiceRole> invoiceRoles = invoiceRoleRepository.findByPartyId(partyId);
        for (InvoiceRole ir : invoiceRoles) {
            ir.setRoleTypeId(role);
        }
        invoiceRoleRepository.saveAll(invoiceRoles);

        // === Remove USER_ROLE entry if exists ===
        userRoleRepository.deleteByUserPartyId(partyId);

        // === Delete old role in PartyRole table ===
        if (!oldRole.isEmpty()) {
            partyRoleRepo.deleteByPartyIdNative(partyId, oldRole);
        }
    }

    
}

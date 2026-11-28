package com.health.users.dto;

import java.util.ArrayList;
import java.util.List;

import com.health.common.dto.ContactDTO;
import com.health.common.dto.ProfileImgDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDetailsDTO {
    private String partyId;
    private String firstName;
    private String lastName;
    private String gender;
    private String personalTitle;
    private String roleTypeId;
    private String groupName;
    private String userLoginId;
    private String mobileNumber;
    private String countryCode;
    private String qualificationDesc;
    private List<String> specialtyNames = new ArrayList<>();
    private String licenseNumber;
    private String auxiliaryUserName;
    private String status;
    private String npiNumber;
    private List<PrivilegesDTO> privileges = new ArrayList<>();

    // Explicit Constructor for JPQL Query
    public UserDetailsDTO(String partyId, String firstName, String lastName, String gender, String personalTitle,
                          String roleTypeId, String groupName, String userLoginId, 
                          String mobileNumber, String countryCode, String qualificationDesc, String licenseNumber, 
                          String auxiliaryUserName, String status,String npiNumber) {
        this.partyId = partyId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.personalTitle = personalTitle;
        this.roleTypeId = roleTypeId;
        this.groupName = groupName;
        this.userLoginId = userLoginId;
        this.mobileNumber = mobileNumber;
        this.countryCode = countryCode;
        this.qualificationDesc = qualificationDesc;
        this.specialtyNames = new ArrayList<>();
        this.licenseNumber = licenseNumber;
        this.auxiliaryUserName = auxiliaryUserName;
        this.status = status;
        this.npiNumber = npiNumber;
        
    }
    
    private List<ContactDTO> contactDetails;

    public List<ContactDTO> getContactDetails() {
        return contactDetails;
    }

    public void setContactDetails(List<ContactDTO> contactDetails) {
        this.contactDetails = contactDetails;
    }
    
    private ProfileImgDTO profileImage;
    public ProfileImgDTO getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(ProfileImgDTO profileImage) {
        this.profileImage = profileImage;
    }
    
    public void setPrivileges(List<PrivilegesDTO> privileges) {
    	this.privileges = privileges;
    }

}


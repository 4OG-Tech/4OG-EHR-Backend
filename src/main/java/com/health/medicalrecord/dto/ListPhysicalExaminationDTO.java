package com.health.medicalrecord.dto;

public interface ListPhysicalExaminationDTO {

	String getImageId();
    String getDataResourceId();
    String getFileName();
    String getType();
    String getBodyPart();
    String getPhysicalFinding();
    String getPhysicalNotes();
    String getHashValue();
    String getCreatedStamp();
    String getLastUpdatedStamp();
    String getUserFullName();
	
}

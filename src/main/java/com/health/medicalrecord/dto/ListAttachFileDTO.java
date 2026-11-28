package com.health.medicalrecord.dto;

public interface ListAttachFileDTO {

	String getAttachFileId();
    String getDataResourceId();
    String getFileDescription();
    String getReportType();
    String getSource();
    String getHashValue();
    String getCreatedStamp();
    String getLastUpdatedStamp();
    String getUserFullName();
	
}

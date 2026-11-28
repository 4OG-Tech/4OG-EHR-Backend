package com.health.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;

@Data
@Document(collection = "healthProfileImage")
public class HealthProfileImage {
    @Id
    private String id; 
    private byte[] imageData;
    private String contentType;
}

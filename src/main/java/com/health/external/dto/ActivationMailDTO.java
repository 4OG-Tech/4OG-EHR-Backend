package com.health.external.dto;

import java.util.List;

import lombok.Data;

@Data
public class ActivationMailDTO {

    private List<String> partyIdTo;
    private String email;
    private String type;
	
}

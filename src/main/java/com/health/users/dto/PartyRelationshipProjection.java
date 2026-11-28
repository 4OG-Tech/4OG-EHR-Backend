package com.health.users.dto;

import java.sql.Date;

public interface PartyRelationshipProjection {
    
    String getPartyIdFrom();

    String getPartyIdTo();

    String getRoleTypeIdFrom();

    String getRoleTypeIdTo();

    Date getFromDate();

    String getStatusId();
}

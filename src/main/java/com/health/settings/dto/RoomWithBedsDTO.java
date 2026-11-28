package com.health.settings.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for room data with bed details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomWithBedsDTO {
    private String roomId;
    private String roomNo;
    private String hospitalWard;
    private String floorNo;
    private String roomType;
    private String roomPrice;
    private String roomStatus;
    private String partyId;
    private Object totalBeds;
    private Object availBeds;
    private List<BedDetailsDTO> beds;
}
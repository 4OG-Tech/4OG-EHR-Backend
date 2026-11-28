package com.health.settings.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListRoomDTO {
    private String roomId;
    private String roomNo;
    private String hospitalWard;
    private String floorNo;
    private String roomType;
    private String totalBeds;
    private String roomPrice;
    private String roomStatus;
    private int availableBedCount;
    private List<String> availableBedNumbers;
}

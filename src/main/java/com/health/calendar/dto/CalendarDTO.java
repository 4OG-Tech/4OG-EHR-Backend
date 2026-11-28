package com.health.calendar.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@RequiredArgsConstructor
public class CalendarDTO {
    @NonNull
    private String partyId;
    
    @NonNull
    private LocalDate date;
}

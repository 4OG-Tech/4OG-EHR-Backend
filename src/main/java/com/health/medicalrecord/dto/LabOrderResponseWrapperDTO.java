package com.health.medicalrecord.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class LabOrderResponseWrapperDTO {
    private List<LabTestOrderDTO> labOrderDetail;
    private List<LabEmailInfoDTO> LabReportDetail;
    private List<String> labels;
}

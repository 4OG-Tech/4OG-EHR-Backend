package com.health.admin.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserDetailDTO {

    private String partyId;
    private String name;
    private String email;
    private String mobile;
    private String country;
    private String createdOn;
    private String statusId;
    private String textNotifications;
    private String emailNotifications;
    private String source;
    private String browser;
    private String password;

    private RelationInfo relation;
    private List<VisitInfo> recentVisits;
    private EPrescribingInfo ePrescribing;
    private LabOrderInfo labOrder;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RelationInfo {
        private String partyIdFrom;
        private String email;
        private String mobile;
        private String statusId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VisitInfo {
        private String fromDate;
        private String thruDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EPrescribingInfo {
        private String vendor;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LabOrderInfo {
        private String vendor;
        private String status;
    }
}

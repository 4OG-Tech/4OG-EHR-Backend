package com.health.external.dto;
import lombok.Data;
import java.util.List;

@Data
public class ClaimAttachmentRequestDTO {
    
    private String controlNumber;
    private String tradingPartnerServiceId;
    private String tradingPartnerName;
    private Submitter submitter;
    private Provider provider;
    private Subscriber subscriber;
    private ClaimInformation claimInformation;

    @Data
    public static class Submitter {
        private String organizationName;
        private String etin;
    }

    @Data
    public static class Provider {
        private String organizationName;
        private String npi;
        private ProviderAddress address;
        private String phoneNumber;
        private String faxNumber;
    }

    @Data
    public static class ProviderAddress {
        private String address1;
        private String city;
        private String state;
        private String postalCode;
    }

    @Data
    public static class Subscriber {
        private String memberId;
        private String firstName;
        private String lastName;
    }

    @Data
    public static class ClaimInformation {
        private String patientControlNumber;
        private String beginClaimServiceDate;
        private String endClaimServiceDate;
        private List<ServiceLine> serviceLines;
    }

    @Data
    public static class ServiceLine {
        private String payerClaimControlNumber;
        private ServiceLineDateInformation serviceLineDateInformation;
        private AttachmentDetails attachmentDetails;
    }

    @Data
    public static class ServiceLineDateInformation {
        private String submissionDate;
    }

    @Data
    public static class AttachmentDetails {
        private String name;
    }
}

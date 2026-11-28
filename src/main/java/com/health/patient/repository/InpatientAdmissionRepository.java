package com.health.patient.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.health.model.entity.InpatientAdmission;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface InpatientAdmissionRepository extends JpaRepository<InpatientAdmission, String> {

	@Query(value = """
	    WITH RECURSIVE patient_hierarchy AS (
	        SELECT PARTY_ID_TO AS PATIENT_ID
	        FROM PARTY_RELATIONSHIP
	        WHERE PARTY_ID_FROM = :partyId
	          AND ROLE_TYPE_ID_TO = 'PATIENT'
	        UNION
	        SELECT pr.PARTY_ID_TO
	        FROM PARTY_RELATIONSHIP pr
	        INNER JOIN PARTY_RELATIONSHIP pu
	            ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO
	        WHERE pu.PARTY_ID_FROM = :partyId
	          AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'FRONT-OFFICE-USER')
	          AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
	    )
	    SELECT
	        CASE
	            WHEN p.PERSONAL_TITLE IS NOT NULL AND p.PERSONAL_TITLE != ''
	                THEN CONCAT(p.PERSONAL_TITLE, '. ', p.FIRST_NAME, ' ', p.LAST_NAME)
	            ELSE CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME)
	        END AS patientName,
	        ipa.ADMISSION_ID AS admissionId,
	        ipa.PARTY_ID AS partyId,
	        ipa.INVOICE_ID AS invoiceId,
	        DATE(ipa.ADMISSION_DATE) AS admissionDate,
	        DATE(ipa.DISCHARGE_DATE) AS dischargeDate,
	        ipa.ADMISSION_TYPE AS admissionType,
	        ipa.BED_ID AS bedId,
	        hb.BED_NO AS bedNo,
	        hr.ROOM_ID AS roomId,
	        hr.ROOM_NO AS roomNo,
	        ipa.DISCHARGE_SUMMARY AS dischargeSummary,
	        ipa.STATUS AS status,
	        CASE
			    WHEN EXISTS (
			        SELECT 1
			        FROM INPATIENT_INVOICE_TRACK iit
			        WHERE iit.ADMISSION_ID = ipa.ADMISSION_ID
			    ) THEN true
			    ELSE false
			END AS hasAtLeastOneInvoice
	    FROM INPATIENT_ADMISSION ipa
	    INNER JOIN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) ph
	        ON ipa.PARTY_ID = ph.PATIENT_ID
	    INNER JOIN PERSON p ON ipa.PARTY_ID = p.PARTY_ID
	    LEFT JOIN HOSPITAL_BED hb ON ipa.BED_ID = hb.BED_ID
	    LEFT JOIN HOSPITAL_ROOM hr ON hb.ROOM_ID = hr.ROOM_ID
	    WHERE 1=1
	    AND (
	            :status IS NULL
	            OR :status = ''
	            OR ipa.STATUS = :status
	        )
	    AND (
	            :admissionType IS NULL
	            OR :admissionType = ''
	            OR ipa.ADMISSION_TYPE = :admissionType
	        )
	    AND (
	            :search IS NULL
	            OR :search = ''
	            OR ipa.ADMISSION_ID LIKE CONCAT('%', :search, '%')
	            OR ipa.PARTY_ID LIKE CONCAT('%', :search, '%')
	            OR LOWER(CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME)) LIKE LOWER(CONCAT('%', :search, '%'))
	        )
	    ORDER BY ipa.UPDATED_TIMESTAMP DESC
	    """,
	    countQuery = """
	    WITH RECURSIVE patient_hierarchy AS (
	        SELECT PARTY_ID_TO AS PATIENT_ID
	        FROM PARTY_RELATIONSHIP
	        WHERE PARTY_ID_FROM = :partyId
	          AND ROLE_TYPE_ID_TO = 'PATIENT'
	        UNION
	        SELECT pr.PARTY_ID_TO
	        FROM PARTY_RELATIONSHIP pr
	        INNER JOIN PARTY_RELATIONSHIP pu
	            ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO
	        WHERE pu.PARTY_ID_FROM = :partyId
	          AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'FRONT-OFFICE-USER')
	          AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
	    )
	    SELECT COUNT(*)
	    FROM INPATIENT_ADMISSION ipa
	    INNER JOIN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) ph
	        ON ipa.PARTY_ID = ph.PATIENT_ID
	    INNER JOIN PERSON p ON ipa.PARTY_ID = p.PARTY_ID
	    WHERE 1=1
	    AND (
	            :status IS NULL
	            OR :status = ''
	            OR ipa.STATUS = :status
	        )
	    AND (
	            :admissionType IS NULL
	            OR :admissionType = ''
	            OR ipa.ADMISSION_TYPE = :admissionType
	        )
	    AND (
	            :search IS NULL
	            OR :search = ''
	            OR ipa.ADMISSION_ID LIKE CONCAT('%', :search, '%')
	            OR ipa.PARTY_ID LIKE CONCAT('%', :search, '%')
	            OR LOWER(CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME)) LIKE LOWER(CONCAT('%', :search, '%'))
	        )
	    """, nativeQuery = true)
	Page<Object[]> findInpatientListByPartyId(
	        @Param("partyId") String partyId,
	        @Param("search") String search,
	        @Param("admissionType") String admissionType,
	        @Param("status") String status,
	        Pageable pageable);

	@Query("SELECT CASE WHEN COUNT(*) > 0 THEN true ELSE false END " +
		"FROM HospitalRoom hr " +
		"JOIN HospitalBed hb ON hr.roomId = hb.hospitalRoom.roomId " +
		"WHERE hr.party.partyId = :partyId " +
		"AND hr.roomId = :roomId " +
		"AND hb.bedId = :bedId " +
		"AND hb.bedStatus = 'AVAILABLE'")
	boolean isBedAvailableForOrganization(
		@Param("partyId") String partyId,
		@Param("roomId") String roomId,
		@Param("bedId") String bedId);

	@Query("SELECT ipa FROM InpatientAdmission ipa WHERE ipa.admissionId = :admissionId")
	Optional<InpatientAdmission> findByAdmissionId(@Param("admissionId") String admissionId);

	@Query("SELECT CASE WHEN COUNT(*) > 0 THEN true ELSE false END FROM InpatientAdmissionTrack iat WHERE iat.inpatientAdmission.admissionId = :admissionId")
	boolean existsTrackByAdmissionId(@Param("admissionId") String admissionId);

	@Query("SELECT ipa.hospitalBed.bedId FROM InpatientAdmission ipa WHERE ipa.patient.partyId = :patientId AND ipa.status = 'BILL_PAID'")
	String findBedIdByPatientIdAndBillPaidStatus(@Param("patientId") String patientId);

	@Query("SELECT ipa FROM InpatientAdmission ipa WHERE ipa.admissionId = :admissionId AND ipa.patient.partyId = :patientId AND ipa.status = 'BILL_PAID'")
	Optional<InpatientAdmission> findByAdmissionIdAndPatientIdAndBillPaidStatus(
		@Param("admissionId") String admissionId,
		@Param("patientId") String patientId);
	
	@Query("""
		SELECT ipa.admissionId, hr.roomNo, hb.bedNo FROM InpatientAdmission ipa 
        JOIN HospitalBed hb ON ipa.hospitalBed.bedId = hb.bedId
        JOIN HospitalRoom hr ON hb.hospitalRoom.roomId = hr.roomId
        WHERE ipa.patient.partyId = :patientId AND ipa.status = 'ADMITTED'
		""")
	List<Object[]> getRoomAndBedByPatientId(@Param("patientId") String patientId);

	// New helper methods
	//List<InpatientAdmission> findByHospitalBedHospitalRoomRoomId(String roomId);

	InpatientAdmission findTopByHospitalBedBedIdOrderByUpdatedTimestampDesc(String bedId);
	
	@Query("""
	    SELECT ia.admissionId, ia.status, ia.invoiceId
	    FROM InpatientAdmission ia
	    WHERE ia.patient.partyId = :partyId
	    ORDER BY ia.updatedTimestamp DESC
	    """)
	List<Object[]> getPatientInvoiceInfo(@Param("partyId") String partyId);

	@Query("""
	    SELECT hr.roomNo, hr.roomPrice, hb.bedNo, ia.admissionDate, ia.status, ia.dischargeSummary
	    FROM InpatientAdmission ia
	    JOIN HospitalBed hb ON ia.hospitalBed.bedId = hb.bedId
	    JOIN HospitalRoom hr ON hb.hospitalRoom.roomId = hr.roomId
	    WHERE ia.patient.partyId = :patientId AND ia.status = 'ADMITTED'
	    ORDER BY ia.updatedTimestamp DESC
	    """)
	List<Object[]> findRoomDetailsByPatientId(@Param("patientId") String patientId);

	Optional<InpatientAdmission> findByInvoiceId(String invoiceId);
	
	@Query("SELECT ipa FROM InpatientAdmission ipa WHERE ipa.patient.partyId = :patientId AND ipa.status = :status")
	Optional<InpatientAdmission> findBypatientIdAndStatus(@Param("patientId") String patientId, @Param("status") InpatientAdmission.AdmissionStatus status);
	
	@Query("SELECT ipa FROM InpatientAdmission ipa WHERE ipa.patient.partyId = :patientId AND ipa.status != AdmissionStatus.DISCHARGED")
	Optional<InpatientAdmission> findCurrentAdmissionByPatientId(@Param("patientId") String patientId);
	
	@Query(
	    value = "SELECT (COALESCE(QUANTITY, 0) * COALESCE(AMOUNT, 0)) AS roomRentTotal " +
	            "FROM INVOICE_ITEM " +
	            "WHERE INVOICE_ID = :invoiceId AND CATEGORY = 'Room Rent'",
	    nativeQuery = true
	)
	Optional<Double> findRoomRentTotal(@Param("invoiceId") String invoiceId);
	
	@Query(
	    value = "SELECT COALESCE(SUM(P.AMOUNT), 0) AS TOTAL " +
	            "FROM PAYMENT_APPLICATION PA " +
	            "JOIN PAYMENT P ON PA.PAYMENT_ID = P.PAYMENT_ID " +
	            "WHERE PA.INVOICE_ID = :invoiceId",
	    nativeQuery = true
	)
	BigDecimal getPaymentTotal(@Param("invoiceId") String invoiceId);
	
	@Query("""
		SELECT ini.category AS category, ipa.admissionId AS admissionId
        FROM InvoiceItem ini
        INNER JOIN InpatientAdmission ipa ON ipa.invoiceId = ini.invoiceId
        WHERE ini.invoiceId = :invoiceId
        AND ini.patientType = 'IN'
        AND ipa.status = :status
		""")
    Map<String, Object> findCategoryAndAdmissionIdByInvoiceIdAndStatus(
            @Param("invoiceId") String invoiceId,
            @Param("status") InpatientAdmission.AdmissionStatus status
    );
	
	@Query("SELECT ipa.admissionDate FROM InpatientAdmission ipa WHERE ipa.hospitalBed.bedId = :bedId AND ipa.status != AdmissionStatus.DISCHARGED")
	Date findActiveAdmissionDateByBedId(@Param("bedId") String bedId);

}
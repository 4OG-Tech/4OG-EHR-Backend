package com.health.admin.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.admin.dto.AdminEprescribingUserDTO;
import com.health.model.entity.EprescribingForm;

@Repository
public interface AdminEprescribingFormRepository extends JpaRepository<EprescribingForm, String> {

    @Query("""
            SELECT new com.health.admin.dto.AdminEprescribingUserDTO(
                e.ePrescribingFormId, e.partyId, e.firstName, e.lastName, e.clientName,
                e.userLoginId, e.mobileNumber, e.ePrescribingStatus, e.epcsStatus, e.progressStage)
            FROM EprescribingForm e
            WHERE (:search IS NULL OR :search = ''
                OR e.firstName LIKE CONCAT('%', :search, '%')
                OR e.lastName LIKE CONCAT('%', :search, '%')
                OR CONCAT(e.firstName, ' ', COALESCE(e.lastName, '')) LIKE CONCAT('%', :search, '%')
                OR e.userLoginId LIKE CONCAT('%', :search, '%')
                OR e.clientName LIKE CONCAT('%', :search, '%'))
            ORDER BY e.ePrescribingFormId DESC
            """)
    Page<AdminEprescribingUserDTO> findAllEprescribingUsers(@Param("search") String search, Pageable pageable);

    @Query(value = """
            SELECT EPF.PARTY_ID,
                   CONCAT(PN.FIRST_NAME, ' ', COALESCE(PN.LAST_NAME, '')),
                   EPF.USER_LOGIN_ID,
                   DATE(EPF.CREATED_TX_STAMP),
                   EPF.E_PRESCRIBING_STATUS
            FROM E_PRESCRIBING_FORM EPF
            JOIN PERSON PN ON PN.PARTY_ID = EPF.PARTY_ID
            WHERE (:search IS NULL OR :search = ''
                OR PN.FIRST_NAME LIKE CONCAT('%', :search, '%')
                OR PN.LAST_NAME LIKE CONCAT('%', :search, '%')
                OR CONCAT(PN.FIRST_NAME, ' ', COALESCE(PN.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                OR EPF.USER_LOGIN_ID LIKE CONCAT('%', :search, '%')
                OR EPF.CLIENT_NAME LIKE CONCAT('%', :search, '%')
                OR EPF.PARTY_ID LIKE CONCAT('%', :search, '%'))
            AND (:fromDate IS NULL OR :fromDate = '' OR EPF.CREATED_TX_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR :toDate = '' OR EPF.CREATED_TX_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            AND (:status IS NULL OR :status = ''
                OR (:status = 'activated' AND EPF.E_PRESCRIBING_STATUS = 'activated')
                OR (:status = 'canceled' AND EPF.E_PRESCRIBING_STATUS IN ('Canceled', 'deactivated', 'cancel_form'))
                OR (:status = 'form_submitted' AND EPF.E_PRESCRIBING_STATUS IN ('form_submitted', 'Form_Submitted', 'admin_form_submitted', 'card_submitted'))
                OR (:status = 'form_submitted_to_chc' AND EPF.E_PRESCRIBING_STATUS = 'form_submitted_to_chc')
                OR (:status = 'pending' AND (EPF.E_PRESCRIBING_STATUS IS NULL OR EPF.E_PRESCRIBING_STATUS = '' OR EPF.E_PRESCRIBING_STATUS = 'Not_Submitted')))
            ORDER BY EPF.CREATED_TX_STAMP DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM E_PRESCRIBING_FORM EPF
            JOIN PERSON PN ON PN.PARTY_ID = EPF.PARTY_ID
            WHERE (:search IS NULL OR :search = ''
                OR PN.FIRST_NAME LIKE CONCAT('%', :search, '%')
                OR PN.LAST_NAME LIKE CONCAT('%', :search, '%')
                OR CONCAT(PN.FIRST_NAME, ' ', COALESCE(PN.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                OR EPF.USER_LOGIN_ID LIKE CONCAT('%', :search, '%')
                OR EPF.CLIENT_NAME LIKE CONCAT('%', :search, '%')
                OR EPF.PARTY_ID LIKE CONCAT('%', :search, '%'))
            AND (:fromDate IS NULL OR :fromDate = '' OR EPF.CREATED_TX_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR :toDate = '' OR EPF.CREATED_TX_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            AND (:status IS NULL OR :status = ''
                OR (:status = 'activated' AND EPF.E_PRESCRIBING_STATUS = 'activated')
                OR (:status = 'canceled' AND EPF.E_PRESCRIBING_STATUS IN ('Canceled', 'deactivated', 'cancel_form'))
                OR (:status = 'form_submitted' AND EPF.E_PRESCRIBING_STATUS IN ('form_submitted', 'Form_Submitted', 'admin_form_submitted', 'card_submitted'))
                OR (:status = 'form_submitted_to_chc' AND EPF.E_PRESCRIBING_STATUS = 'form_submitted_to_chc')
                OR (:status = 'pending' AND (EPF.E_PRESCRIBING_STATUS IS NULL OR EPF.E_PRESCRIBING_STATUS = '' OR EPF.E_PRESCRIBING_STATUS = 'Not_Submitted')))
            """,
            nativeQuery = true)
    Page<Object[]> findAllEprescribingUsersFiltered(
            @Param("search") String search,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            @Param("status") String status,
            Pageable pageable);

    @Query(value = """
            SELECT EPF.PARTY_ID,
                   CONCAT(PN.FIRST_NAME, ' ', COALESCE(PN.LAST_NAME, '')),
                   EPF.USER_LOGIN_ID,
                   DATE(EPF.CREATED_TX_STAMP),
                   EPF.E_PRESCRIBING_STATUS
            FROM E_PRESCRIBING_FORM EPF
            JOIN PERSON PN ON PN.PARTY_ID = EPF.PARTY_ID
            WHERE (:search IS NULL OR :search = ''
                OR PN.FIRST_NAME LIKE CONCAT('%', :search, '%')
                OR PN.LAST_NAME LIKE CONCAT('%', :search, '%')
                OR CONCAT(PN.FIRST_NAME, ' ', COALESCE(PN.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                OR EPF.USER_LOGIN_ID LIKE CONCAT('%', :search, '%')
                OR EPF.CLIENT_NAME LIKE CONCAT('%', :search, '%')
                OR EPF.PARTY_ID LIKE CONCAT('%', :search, '%'))
            AND (:fromDate IS NULL OR :fromDate = '' OR EPF.CREATED_TX_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR :toDate = '' OR EPF.CREATED_TX_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            AND (:status IS NULL OR :status = ''
                OR (:status = 'activated' AND EPF.E_PRESCRIBING_STATUS = 'activated')
                OR (:status = 'canceled' AND EPF.E_PRESCRIBING_STATUS IN ('Canceled', 'deactivated', 'cancel_form'))
                OR (:status = 'form_submitted' AND EPF.E_PRESCRIBING_STATUS IN ('form_submitted', 'Form_Submitted', 'admin_form_submitted', 'card_submitted'))
                OR (:status = 'form_submitted_to_chc' AND EPF.E_PRESCRIBING_STATUS = 'form_submitted_to_chc')
                OR (:status = 'pending' AND (EPF.E_PRESCRIBING_STATUS IS NULL OR EPF.E_PRESCRIBING_STATUS = '' OR EPF.E_PRESCRIBING_STATUS = 'Not_Submitted')))
            ORDER BY EPF.CREATED_TX_STAMP DESC
            """, nativeQuery = true)
    List<Object[]> findAllEprescribingUsersForExport(
            @Param("search") String search,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            @Param("status") String status);

    Optional<EprescribingForm> findByPartyId(String partyId);

    @Modifying
    @Transactional
    @Query("UPDATE EprescribingForm e SET e.ePrescribingStatus = :status WHERE e.partyId = :partyId")
    int updateEprescribingStatusByPartyId(@Param("status") String status, @Param("partyId") String partyId);

    @Modifying
    @Transactional
    @Query("UPDATE EprescribingForm e SET e.epcsStatus = :epcsStatus WHERE e.partyId = :partyId")
    int updateEpcsStatusByPartyId(@Param("epcsStatus") String epcsStatus, @Param("partyId") String partyId);

    @Modifying
    @Transactional
    @Query("UPDATE EprescribingForm e SET e.progressStage = :progressStage WHERE e.partyId = :partyId")
    int updateProgressStageByPartyId(@Param("progressStage") Integer progressStage, @Param("partyId") String partyId);

    @Modifying
    @Transactional
    int deleteByPartyId(String partyId);
}

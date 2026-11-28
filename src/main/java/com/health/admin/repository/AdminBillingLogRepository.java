package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Party;

@Repository
public interface AdminBillingLogRepository extends JpaRepository<Party, String> {

    @Query(value = """
            SELECT
                I.INVOICE_ID,
                I.INVOICE_DATE,
                I.PARTY_ID,
                I.PARTY_ID_FROM,
                PP.FIRST_NAME AS p_firstName,
                PP.LAST_NAME  AS p_lastName,
                DP.FIRST_NAME AS d_firstName,
                DP.LAST_NAME  AS d_lastName,
                COALESCE((SELECT SUM(II.AMOUNT * II.QUANTITY)
                          FROM INVOICE_ITEM II
                          WHERE II.INVOICE_ID = I.INVOICE_ID), 0) AS invoiceAmount,
                COALESCE((SELECT SUM(P.AMOUNT)
                          FROM PAYMENT_APPLICATION PA
                          JOIN PAYMENT P ON PA.PAYMENT_ID = P.PAYMENT_ID
                          WHERE PA.INVOICE_ID = I.INVOICE_ID), 0) AS paidAmount
            FROM INVOICE I
            LEFT JOIN PERSON PP ON PP.PARTY_ID = I.PARTY_ID
            LEFT JOIN PERSON DP ON DP.PARTY_ID = I.PARTY_ID_FROM
            WHERE (:userPartyId IS NULL OR I.PARTY_ID_FROM = :userPartyId)
              AND (:patientPartyId IS NULL OR I.PARTY_ID = :patientPartyId)
              AND (:invoiceId IS NULL OR I.INVOICE_ID = :invoiceId)
              AND (:fromDate IS NULL OR I.INVOICE_DATE >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR I.INVOICE_DATE <= CONCAT(:toDate, ' 23:59:59'))
              AND COALESCE((SELECT SUM(II_G.AMOUNT * II_G.QUANTITY)
                            FROM INVOICE_ITEM II_G
                            WHERE II_G.INVOICE_ID = I.INVOICE_ID), 0) > 0
              AND (
                    :paymentStatus IS NULL
                    OR (:paymentStatus = 'paid' AND
                        COALESCE((SELECT SUM(II2.AMOUNT * II2.QUANTITY)
                                  FROM INVOICE_ITEM II2
                                  WHERE II2.INVOICE_ID = I.INVOICE_ID), 0) <=
                        COALESCE((SELECT SUM(P2.AMOUNT)
                                  FROM PAYMENT_APPLICATION PA2
                                  JOIN PAYMENT P2 ON PA2.PAYMENT_ID = P2.PAYMENT_ID
                                  WHERE PA2.INVOICE_ID = I.INVOICE_ID), 0))
                    OR (:paymentStatus NOT IN ('paid') AND
                        COALESCE((SELECT SUM(II3.AMOUNT * II3.QUANTITY)
                                  FROM INVOICE_ITEM II3
                                  WHERE II3.INVOICE_ID = I.INVOICE_ID), 0) >
                        COALESCE((SELECT SUM(P3.AMOUNT)
                                  FROM PAYMENT_APPLICATION PA3
                                  JOIN PAYMENT P3 ON PA3.PAYMENT_ID = P3.PAYMENT_ID
                                  WHERE PA3.INVOICE_ID = I.INVOICE_ID), 0))
              )
            ORDER BY I.INVOICE_DATE DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM INVOICE I
            LEFT JOIN PERSON PP ON PP.PARTY_ID = I.PARTY_ID
            LEFT JOIN PERSON DP ON DP.PARTY_ID = I.PARTY_ID_FROM
            WHERE (:userPartyId IS NULL OR I.PARTY_ID_FROM = :userPartyId)
              AND (:patientPartyId IS NULL OR I.PARTY_ID = :patientPartyId)
              AND (:invoiceId IS NULL OR I.INVOICE_ID = :invoiceId)
              AND (:fromDate IS NULL OR I.INVOICE_DATE >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR I.INVOICE_DATE <= CONCAT(:toDate, ' 23:59:59'))
              AND COALESCE((SELECT SUM(II_G.AMOUNT * II_G.QUANTITY)
                            FROM INVOICE_ITEM II_G
                            WHERE II_G.INVOICE_ID = I.INVOICE_ID), 0) > 0
              AND (
                    :paymentStatus IS NULL
                    OR (:paymentStatus = 'paid' AND
                        COALESCE((SELECT SUM(II2.AMOUNT * II2.QUANTITY)
                                  FROM INVOICE_ITEM II2
                                  WHERE II2.INVOICE_ID = I.INVOICE_ID), 0) <=
                        COALESCE((SELECT SUM(P2.AMOUNT)
                                  FROM PAYMENT_APPLICATION PA2
                                  JOIN PAYMENT P2 ON PA2.PAYMENT_ID = P2.PAYMENT_ID
                                  WHERE PA2.INVOICE_ID = I.INVOICE_ID), 0))
                    OR (:paymentStatus NOT IN ('paid') AND
                        COALESCE((SELECT SUM(II3.AMOUNT * II3.QUANTITY)
                                  FROM INVOICE_ITEM II3
                                  WHERE II3.INVOICE_ID = I.INVOICE_ID), 0) >
                        COALESCE((SELECT SUM(P3.AMOUNT)
                                  FROM PAYMENT_APPLICATION PA3
                                  JOIN PAYMENT P3 ON PA3.PAYMENT_ID = P3.PAYMENT_ID
                                  WHERE PA3.INVOICE_ID = I.INVOICE_ID), 0))
              )
            """,
            nativeQuery = true)
    Page<Object[]> findBillingLogs(
            @Param("userPartyId") String userPartyId,
            @Param("patientPartyId") String patientPartyId,
            @Param("invoiceId") String invoiceId,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            @Param("paymentStatus") String paymentStatus,
            Pageable pageable);

    @Query(value = """
            SELECT DISTINCT I.INVOICE_ID
            FROM INVOICE I
            WHERE (:search IS NULL OR I.INVOICE_ID LIKE CONCAT(:search, '%'))
              AND (:userPartyId IS NULL OR I.PARTY_ID_FROM = :userPartyId)
              AND (:patientPartyId IS NULL OR I.PARTY_ID = :patientPartyId)
            ORDER BY I.INVOICE_ID DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> searchBillIds(@Param("search") String search,
            @Param("userPartyId") String userPartyId,
            @Param("patientPartyId") String patientPartyId);

    @Query(value = """
            SELECT
                COALESCE(SUM(sub.invoice_total), 0) AS total,
                COALESCE(SUM(sub.paid_total), 0) AS paid,
                COALESCE(SUM(CASE WHEN sub.invoice_total > sub.paid_total THEN sub.invoice_total - sub.paid_total ELSE 0 END), 0) AS unpaid,
                COALESCE(SUM(CASE WHEN sub.paid_total > sub.invoice_total THEN sub.paid_total - sub.invoice_total ELSE 0 END), 0) AS overpaid
            FROM (
                SELECT
                    I.INVOICE_ID,
                    COALESCE((SELECT SUM(II.AMOUNT * II.QUANTITY)
                              FROM INVOICE_ITEM II
                              WHERE II.INVOICE_ID = I.INVOICE_ID), 0) AS invoice_total,
                    COALESCE((SELECT SUM(P.AMOUNT)
                              FROM PAYMENT_APPLICATION PA
                              JOIN PAYMENT P ON PA.PAYMENT_ID = P.PAYMENT_ID
                              WHERE PA.INVOICE_ID = I.INVOICE_ID), 0) AS paid_total
                FROM INVOICE I
                WHERE (:userPartyId IS NULL OR I.PARTY_ID_FROM = :userPartyId)
                  AND (:patientPartyId IS NULL OR I.PARTY_ID = :patientPartyId)
                  AND (:invoiceId IS NULL OR I.INVOICE_ID = :invoiceId)
                  AND (:fromDate IS NULL OR I.INVOICE_DATE >= CONCAT(:fromDate, ' 00:00:00'))
                  AND (:toDate IS NULL OR I.INVOICE_DATE <= CONCAT(:toDate, ' 23:59:59'))
                  AND (
                      EXISTS (SELECT 1 FROM INVOICE_ITEM II_V WHERE II_V.INVOICE_ID = I.INVOICE_ID)
                      OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PA_V WHERE PA_V.INVOICE_ID = I.INVOICE_ID)
                  )
            ) AS sub
            WHERE sub.invoice_total > 0
              AND (:paymentStatus IS NULL
                   OR (:paymentStatus = 'paid' AND sub.invoice_total <= sub.paid_total)
                   OR (:paymentStatus != 'paid' AND sub.invoice_total > sub.paid_total))
            """,
            nativeQuery = true)
    List<Object[]> findBillingStats(
            @Param("userPartyId") String userPartyId,
            @Param("patientPartyId") String patientPartyId,
            @Param("invoiceId") String invoiceId,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            @Param("paymentStatus") String paymentStatus);

    @Query(value = """
            SELECT
                I.INVOICE_ID,
                I.INVOICE_DATE,
                I.PARTY_ID,
                I.PARTY_ID_FROM,
                PP.FIRST_NAME AS p_firstName,
                PP.LAST_NAME  AS p_lastName,
                DP.FIRST_NAME AS d_firstName,
                DP.LAST_NAME  AS d_lastName,
                COALESCE((SELECT SUM(II.AMOUNT * II.QUANTITY)
                          FROM INVOICE_ITEM II
                          WHERE II.INVOICE_ID = I.INVOICE_ID), 0) AS invoiceAmount,
                COALESCE((SELECT SUM(P.AMOUNT)
                          FROM PAYMENT_APPLICATION PA
                          JOIN PAYMENT P ON PA.PAYMENT_ID = P.PAYMENT_ID
                          WHERE PA.INVOICE_ID = I.INVOICE_ID), 0) AS paidAmount
            FROM INVOICE I
            LEFT JOIN PERSON PP ON PP.PARTY_ID = I.PARTY_ID
            LEFT JOIN PERSON DP ON DP.PARTY_ID = I.PARTY_ID_FROM
            WHERE (:userPartyId IS NULL OR I.PARTY_ID_FROM = :userPartyId)
              AND (:patientPartyId IS NULL OR I.PARTY_ID = :patientPartyId)
              AND (:invoiceId IS NULL OR I.INVOICE_ID = :invoiceId)
              AND (:fromDate IS NULL OR I.INVOICE_DATE >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR I.INVOICE_DATE <= CONCAT(:toDate, ' 23:59:59'))
              AND COALESCE((SELECT SUM(II_G.AMOUNT * II_G.QUANTITY)
                            FROM INVOICE_ITEM II_G
                            WHERE II_G.INVOICE_ID = I.INVOICE_ID), 0) > 0
              AND (
                    :paymentStatus IS NULL
                    OR (:paymentStatus = 'paid' AND
                        COALESCE((SELECT SUM(II2.AMOUNT * II2.QUANTITY)
                                  FROM INVOICE_ITEM II2
                                  WHERE II2.INVOICE_ID = I.INVOICE_ID), 0) <=
                        COALESCE((SELECT SUM(P2.AMOUNT)
                                  FROM PAYMENT_APPLICATION PA2
                                  JOIN PAYMENT P2 ON PA2.PAYMENT_ID = P2.PAYMENT_ID
                                  WHERE PA2.INVOICE_ID = I.INVOICE_ID), 0))
                    OR (:paymentStatus NOT IN ('paid') AND
                        COALESCE((SELECT SUM(II3.AMOUNT * II3.QUANTITY)
                                  FROM INVOICE_ITEM II3
                                  WHERE II3.INVOICE_ID = I.INVOICE_ID), 0) >
                        COALESCE((SELECT SUM(P3.AMOUNT)
                                  FROM PAYMENT_APPLICATION PA3
                                  JOIN PAYMENT P3 ON PA3.PAYMENT_ID = P3.PAYMENT_ID
                                  WHERE PA3.INVOICE_ID = I.INVOICE_ID), 0))
              )
            ORDER BY I.INVOICE_DATE DESC
            """,
            nativeQuery = true)
    List<Object[]> findBillingLogsForExport(
            @Param("userPartyId") String userPartyId,
            @Param("patientPartyId") String patientPartyId,
            @Param("invoiceId") String invoiceId,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            @Param("paymentStatus") String paymentStatus);
}

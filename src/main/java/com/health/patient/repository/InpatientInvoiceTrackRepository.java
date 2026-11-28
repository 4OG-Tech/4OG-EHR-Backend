package com.health.patient.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.InpatientInvoiceTrack;

@Repository
public interface InpatientInvoiceTrackRepository extends JpaRepository<InpatientInvoiceTrack, String> {

    boolean existsByInvoiceId(String invoiceId);

    @Query("SELECT iit.inpatientAdmission.admissionId FROM InpatientInvoiceTrack iit WHERE iit.invoiceId = :invoiceId")
    String findAdmissionIdByInvoiceId(@Param("invoiceId") String invoiceId);

    @Query("SELECT iit.invoiceId FROM InpatientInvoiceTrack iit WHERE iit.inpatientAdmission.admissionId = :admissionId")
    List<String> findInvoiceIdsByAdmissionId(@Param("admissionId") String admissionId);

    @Transactional
    @Modifying
    @Query("DELETE FROM InpatientInvoiceTrack iit WHERE iit.invoiceId = :invoiceId")
    void deleteByInvoiceId(@Param("invoiceId") String invoiceId);
    
}

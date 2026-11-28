package com.health.external.repository;

import com.health.model.entity.RcmEnrollmentForm;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface RcmEnrollmentRepository extends JpaRepository<RcmEnrollmentForm, String> {
    
    List<RcmEnrollmentForm> findByPartyIdFrom(String partyIdFrom);
    
    @Modifying
    @Transactional
    @Query("""
        UPDATE RcmEnrollmentForm f
           SET f.statusId = 'Form_Submitted'
         WHERE f.partyIdFrom = :partyIdFrom
           AND f.statusId = 'Not_Submitted'
    """)
    int updateFormStatusByPartyIdFrom(@Param("partyIdFrom") String partyIdFrom);



}

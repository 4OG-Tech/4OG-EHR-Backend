package com.health.external.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.model.entity.LabOrderForm;

public interface LabOrderFormRepository extends JpaRepository<LabOrderForm, String> {
    
    List<LabOrderForm> findByPartyIdFrom(String partyIdFrom);

    Optional<LabOrderForm> findFirstByPartyIdFrom(String partyIdFrom);
    
    boolean existsByPartyIdTo(String partyIdTo);
    
    @Query("SELECT COUNT(l) > 0 FROM LabOrderForm l WHERE l.partyIdTo = :partyIdTo AND LOWER(l.labOrderStatus) = 'activated'")
    boolean existsActivatedLabOrderForm(@Param("partyIdTo") String partyIdTo);
    
    @Query("SELECT l.labOrderStatus FROM LabOrderForm l WHERE l.partyIdTo = :partyIdTo")
    String findLabOrderStatusByPartyIdTo(@Param("partyIdTo") String partyIdTo);

    @Query("SELECT L.labName FROM LabOrderForm L WHERE L.partyIdTo = :partyIdTo")
    String findLabNameByPartyIdTo(@Param("partyIdTo") String partyIdTo);


}

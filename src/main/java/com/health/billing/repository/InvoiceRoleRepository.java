package com.health.billing.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.InvoiceRole;
import com.health.model.entity.InvoiceRoleIdCK;
@Repository
public interface InvoiceRoleRepository extends JpaRepository<InvoiceRole, InvoiceRoleIdCK>{
	
	@Transactional
 	@Modifying
 	@Query("DELETE FROM InvoiceRole pa WHERE pa.invoiceId = :invoiceId")
 	void deleteByInvoiceId(@Param("invoiceId") String invoiceId);
	
	@Query("SELECT ir FROM InvoiceRole ir WHERE ir.partyId = :partyId")
    List<InvoiceRole> findByPartyId(@Param("partyId") String partyId);
	
}

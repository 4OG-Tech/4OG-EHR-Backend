package com.health.billing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.InvoiceStatus;

@Repository
public interface InvoiceStatusRepository extends JpaRepository<InvoiceStatus, String>{
	
	@Transactional
 	@Modifying
 	@Query("DELETE FROM InvoiceStatus pa WHERE pa.invoiceId = :invoiceId")
 	void deleteByInvoiceId(@Param("invoiceId") String invoiceId);
	
}

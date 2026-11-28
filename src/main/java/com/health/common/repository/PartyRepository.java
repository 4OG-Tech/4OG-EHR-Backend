package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.health.model.entity.Party;

@Repository
public interface PartyRepository  extends JpaRepository <Party, String> {

	@Query("SELECT py.status.statusId FROM Party py WHERE py.partyId = :partyId")
    String getPartyStatusById(@Param("partyId") String partyId);
	
	boolean existsByPartyId(String partyId);
	
	@Transactional
	@Modifying
	@Query("UPDATE Party p SET p.status.statusId = :statusId WHERE p.partyId IN :partyIds")
	void bulkUpdateStatus(@Param("partyIds") List<String> partyIds, @Param("statusId") String statusId);

	@Transactional
	@Modifying
	@Query("UPDATE Party p SET p.status.statusId = :statusId, p.reactivatedUser = :reactivatedUser, p.reasonForSuspended = :reason WHERE p.partyId IN :partyIds")
	void bulkUpdateStatusWithReason(@Param("partyIds") List<String> partyIds, @Param("statusId") String statusId, @Param("reactivatedUser") String reactivatedUser, @Param("reason") String reason);

	@Transactional
	@Modifying
	@Query("UPDATE Party p SET p.status.statusId = NULL WHERE p.partyId = :partyId")
	void reactivePatient(@Param("partyId") String partyId);
	
	@Query("SELECT subsCancelledCycleEnd FROM Party WHERE partyId = :partyId")
    String getSubCycleEndByPartyId(@Param("partyId") String partyId);

//	Optional<Party> findByEmailIgnoreCase(String email);
}

package com.health.medicalrecord.repository;

import com.health.model.entity.PartyRefer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface HealthCareReferRepository extends JpaRepository<PartyRefer, String> {

	@Query("""
		    SELECT pr FROM PartyRefer pr
		    WHERE pr.partyId = :partyId 
		    AND pr.email = :email 
		    AND pr.referredByPartyId = :partyIdFrom
		    """)
		Optional<PartyRefer> findExistingRefer(
		    @Param("partyId") String partyId,
		    @Param("email") String email,
		    @Param("partyIdFrom") String partyIdFrom
		);

	List<PartyRefer> findByHealthCareVisitId(String healthCareVisitId);
	
    boolean existsByHealthCareVisitId(String visitId);

	
	@Query("SELECT pr.referId, pr.partyId, pr.referredByPartyId, pr.referredToPartyId, " +
		       "pr.name, pr.email, pr.mobileCountryCode, pr.countryCode, pr.phone, pr.notes, pr.healthCareVisitId, " +
		       "pr.fromTime, pr.thruTime " +
		       "FROM PartyRefer pr " +
		       "WHERE pr.partyId = :partyId " +
		       "AND ((:visitId IS NULL OR :visitId = '') OR pr.healthCareVisitId < :visitId) " +
		       "AND (" +
		       "LOWER(pr.referredToPartyId) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
		       "LOWER(pr.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
		       "LOWER(pr.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
		       "LOWER(pr.phone) LIKE LOWER(CONCAT('%', :search, '%'))" +
		       ") " +
		       "ORDER BY pr.referId DESC")
		Page<Object[]> findCompleteReferrals(
		    @Param("partyId") String partyId,
		    @Param("visitId") String visitId,
		    @Param("search") String search,
		    Pageable pageable);

	@Transactional
    @Modifying
    @Query("DELETE FROM PartyRefer h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);

	boolean existsByPhone(String phoneNumber);

}

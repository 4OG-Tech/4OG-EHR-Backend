package com.health.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.PartyLabel;

import jakarta.transaction.Transactional;

@Repository
public interface PartyLabelRepository extends JpaRepository<PartyLabel, String> {
	
	@Query("SELECT CASE WHEN EXISTS (" +
		       "SELECT 1 FROM PartyLabel pl " +
		       "WHERE pl.id.partyId = :partyId " +
		       "AND pl.id.label = :labelName " +
		       "AND pl.id.module = 'PERSON') " +
		       "THEN true ELSE false END")
		boolean existsByPartyIdAndLabelInPerson(@Param("partyId") String partyId,
		                                        @Param("labelName") String labelName);

	@Query("SELECT pl.id.labelId FROM PartyLabel pl WHERE pl.id.partyId = :partyId AND pl.id.module = 'PERSON' AND pl.id.label = :labelName")
		String findLabelIdByPartyIdAndLabelInPerson(@Param("partyId") String partyId, @Param("labelName") String labelName);
	
	@Query("SELECT pl.id.labelId, pl.id.label FROM PartyLabel pl WHERE pl.id.partyId = :partyId AND pl.id.module = :module")
	List<String> findLabelsByPartyId(@Param("partyId") String partyId, @Param("module") String module);
	
	@Query("SELECT pl FROM PartyLabel pl WHERE pl.id.labelId = :labelId")
	Optional<PartyLabel> findLabel(@Param("labelId") String labelId);
	
	@Modifying
	@Transactional
	@Query("UPDATE PartyLabel p " +
	       "SET p.id.label = :newLabel " +
	       "WHERE p.id.partyId = :partyId " +
	       "AND p.id.labelId = :labelId " +
	       "AND p.id.module = :module")
	int updateLabel(
	        @Param("partyId") String partyId,
	        @Param("labelId") String labelId,
	        @Param("module") String module,
	        @Param("newLabel") String newLabel
	);
	
	@Modifying
	@Transactional
	@Query("DELETE FROM PartyLabel p " +
	       "WHERE p.id.partyId = :partyId " +
	       "AND p.id.labelId = :labelId " +
	       "AND p.id.module = :module " +
	       "AND p.id.label = :labelName")
	int deleteLabel(
	        @Param("partyId") String partyId,
	        @Param("labelId") String labelId,
	        @Param("module") String module,
	        @Param("labelName") String labelName
	);
	@Query("SELECT CASE WHEN COUNT(pl) > 0 THEN true ELSE false END " +
		       "FROM PartyLabel pl " +
		       "WHERE pl.id.labelId = :labelId AND pl.id.partyId = :partyId")
		boolean existsByLabelIdAndPartyId(@Param("labelId") String labelId, 
		                                  @Param("partyId") String partyId);
	};

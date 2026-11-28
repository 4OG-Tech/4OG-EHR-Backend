package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.CustomFormList;

@Repository
public interface CustomFormListRepository extends JpaRepository<CustomFormList, String> {
	@Query("SELECT c FROM CustomFormList c WHERE c.partyId = :partyId")
	List<CustomFormList> getFormsByPartyId(@Param("partyId") String partyId);	

	@Query("SELECT c FROM CustomFormList c WHERE c.partyId = :partyId")
	Page<CustomFormList> getFormsByPartyId(@Param("partyId") String partyId, Pageable pageable);
		
	boolean existsByFormTitle(String formTitle);

	@Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END " +
		       "FROM CustomFormList c " +
		       "WHERE c.formTitle = :formTitle AND c.formId <> :formId")
	boolean existsFormTitleForOtherId(@Param("formTitle") String formTitle,
		                                  @Param("formId") String formId);

}

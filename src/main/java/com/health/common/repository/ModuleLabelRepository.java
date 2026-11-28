package com.health.common.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.ModuleLabel;
import com.health.model.entity.ModuleLabelIdCK;

@Repository
public interface ModuleLabelRepository extends JpaRepository<ModuleLabel, ModuleLabelIdCK> {
	
	@Modifying
	@Query("""
	    DELETE FROM ModuleLabel ml
	    WHERE ml.id.labelId IN :labelIds
	      AND ml.id.moduleAssignId = :partyId
	      AND ml.id.module = :module
	""")
	void deleteAllByLabelIds(
	    @Param("labelIds") Set<String> labelIds,
	    @Param("partyId") String partyId,
	    @Param("module") String module
	);
	
	
	@Query("SELECT pl.id.label FROM PartyLabel pl WHERE pl.id.partyId = :partyId AND pl.id.module = :module AND (:label IS NULL OR LOWER(pl.id.label) LIKE LOWER(CONCAT('%', :label, '%')))")
	List<String> findLabelsByOganizationId(@Param("partyId") String partyId, @Param("module") String module, @Param("label") String label);
	
	@Query("SELECT ml.id.labelId FROM ModuleLabel ml WHERE ml.id.moduleAssignId = :partyId AND ml.id.module = :module")
	Set<String> findLabelIdsByModuleIdAndType(@Param("partyId") String partyId, @Param("module") String module);
	
	@Query("SELECT pl.id.label FROM PartyLabel pl JOIN ModuleLabel ml ON pl.id.labelId = ml.id.labelId WHERE ml.id.moduleAssignId = :moduleAssignId AND ml.id.module = :module")
	Set<String> findLabelsByModuleAssignId(@Param("moduleAssignId") String moduleAssignId, @Param("module") String module);
	
}

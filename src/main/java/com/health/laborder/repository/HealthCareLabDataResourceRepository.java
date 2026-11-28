package com.health.laborder.repository;

import com.health.model.entity.HealthCareLabDataResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface HealthCareLabDataResourceRepository extends JpaRepository<HealthCareLabDataResource, String> {
	List<HealthCareLabDataResource> findByHealthCareLabDataResourceId(String id);
    
    @Query("SELECT r FROM HealthCareLabDataResource r WHERE r.healthCareLabId = :labId  ORDER BY r.fromDate DESC")
    List<HealthCareLabDataResource> findLabDataByLabId(@Param("labId") String labId);

    List<HealthCareLabDataResource> findAllByHealthCareLabDataResourceIdIn(List<String> resourceIds);

	void deleteAllByHealthCareLabDataResourceIdIn(List<String> dataResourceIds);
	
	@Query("SELECT h.healthCareLabDataResourceId FROM HealthCareLabDataResource h WHERE h.healthCareLabDataResourceId IN :ids")
	List<String> findExistingIds(@Param("ids") List<String> ids);

	@Query("SELECT DISTINCT r.healthCareLabId FROM HealthCareLabDataResource r WHERE r.healthCareLabId IN :labIds")
	List<String> findLabDataResourceIdsByLabIdIn(@Param("labIds") List<String> labIds);
	
	@Query("SELECT r FROM HealthCareLabDataResource r WHERE r.healthCareLabId = :labId AND " +
		       "(:search IS NULL OR LOWER(r.fileName) LIKE LOWER(CONCAT('%', :search, '%')))")
		Page<HealthCareLabDataResource> findByLabIdWithSearch(
		        @Param("labId") String labId,
		        @Param("search") String search,
		        Pageable pageable);

	void deleteByHealthCareLabId(String healthCareLaboratoryId);
}

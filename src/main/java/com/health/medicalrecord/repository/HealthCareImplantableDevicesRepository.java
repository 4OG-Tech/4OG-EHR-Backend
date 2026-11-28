package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareImplantableDevices;

@Repository
public interface HealthCareImplantableDevicesRepository extends JpaRepository<HealthCareImplantableDevices, String> {

	
	@Query(value = """
		    SELECT 
		        HCD.HEALTH_CARE_DEVICE_ID,
		        HCD.HEALTH_CARE_VISIT_ID,
		        HCD.PARTY_ID,
		        HCD.UDI,
		        HCD.UDI_JSON,
		        HCD.DEVICE_NOTES,
		        HCD.DI_JSON,
		        HCD.STATUS,
		        HCD.FROM_DATE,
		        HCD.THRU_DATE,
		        HCD.EXPIRATION_DATE,
		        HCD.MANUFACTURE_DATE,
		        DATE_FORMAT(HCD.CREATED_STAMP, '%Y-%m-%d %r') AS createdStamp,
                DATE_FORMAT(HCD.LAST_UPDATED_STAMP, '%Y-%m-%d %r') AS lastUpdatedStamp,
		        HCD.USER_FULLNAME
		    FROM HEALTH_CARE_IMPLANTABLE_DEVICES HCD
		    WHERE HCD.PARTY_ID = :partyId
		      AND (HCD.HEALTH_CARE_VISIT_ID = :visitId)
		    ORDER BY HCD.HEALTH_CARE_DEVICE_ID ASC
		    """,
		    nativeQuery = true)
		List<Object[]> findImplantableDevicesWithoutVisit(
		    @Param("partyId") String partyId,
		    @Param("visitId") String visitId
		);
		
		@Query(value = """
			    SELECT 
			        HCD.HEALTH_CARE_DEVICE_ID,
			        HCD.HEALTH_CARE_VISIT_ID,
			        HCD.PARTY_ID,
			        HCD.UDI,
			        HCD.UDI_JSON,
			        HCD.DEVICE_NOTES,
			        HCD.DI_JSON,
			        HCD.STATUS,
			        HCD.FROM_DATE,
			        HCD.THRU_DATE,
			        HCD.EXPIRATION_DATE,
			        HCD.MANUFACTURE_DATE
			    FROM HEALTH_CARE_IMPLANTABLE_DEVICES HCD
			    WHERE HCD.HEALTH_CARE_VISIT_ID = :visitId
			    ORDER BY HCD.HEALTH_CARE_DEVICE_ID DESC
			    """,
			    nativeQuery = true)
			List<Object[]> findImplantableDevicesByVisit(
			    @Param("visitId") String visitId
			);
		
		@Query(value = """
			    SELECT 
			        HCD.HEALTH_CARE_DEVICE_ID,
			        HCD.HEALTH_CARE_VISIT_ID,
			        HCD.PARTY_ID,
			        HCD.UDI,
			        HCD.UDI_JSON,
			        HCD.DEVICE_NOTES,
			        HCD.DI_JSON,
			        HCD.STATUS,
			        HCD.FROM_DATE,
			        HCD.THRU_DATE,
			        HCD.EXPIRATION_DATE,
			        HCD.MANUFACTURE_DATE
			    FROM HEALTH_CARE_IMPLANTABLE_DEVICES HCD
			    WHERE HCD.PARTY_ID = :partyId
			      AND HCD.STATUS = 'ACTIVE'
			      AND ((:visitId IS NULL OR :visitId = '') OR HCD.HEALTH_CARE_VISIT_ID < :visitId)
			    ORDER BY HCD.THRU_DATE DESC
			    """,
			    countQuery = """
			    SELECT COUNT(*)
			    FROM HEALTH_CARE_IMPLANTABLE_DEVICES HCD
			    WHERE HCD.PARTY_ID = :partyId
			      AND HCD.STATUS = 'ACTIVE'
			      AND ((:visitId IS NULL OR :visitId = '') OR HCD.HEALTH_CARE_VISIT_ID < :visitId)
			    """,
			    nativeQuery = true)
			Page<Object[]> findcurdImplantableDevices(@Param("partyId") String partyId,@Param("visitId") String visitId, Pageable pageable);



			@Query(value = """
				    SELECT 
				        HCD.HEALTH_CARE_DEVICE_ID,
				        HCD.HEALTH_CARE_VISIT_ID,
				        HCD.PARTY_ID,
				        HCD.UDI,
				        HCD.UDI_JSON,
				        HCD.DEVICE_NOTES,
				        HCD.DI_JSON,
				        HCD.STATUS,
				        HCD.FROM_DATE,
				        HCD.THRU_DATE,
				        HCD.EXPIRATION_DATE,
				        HCD.MANUFACTURE_DATE
				    FROM HEALTH_CARE_IMPLANTABLE_DEVICES HCD
				    WHERE HCD.PARTY_ID = :partyId
				      AND HCD.STATUS = 'INACTIVE'
				      AND ((:visitId IS NULL OR :visitId = '') OR HCD.HEALTH_CARE_VISIT_ID < :visitId)
				    ORDER BY HCD.THRU_DATE DESC
				    """,
				    countQuery = """
				    SELECT COUNT(*)
				    FROM HEALTH_CARE_IMPLANTABLE_DEVICES HCD
				    WHERE HCD.PARTY_ID = :partyId
				      AND HCD.STATUS = 'INACTIVE'
				      AND ((:visitId IS NULL OR :visitId = '') OR HCD.HEALTH_CARE_VISIT_ID < :visitId)
				    """,
				    nativeQuery = true)
				Page<Object[]> findUncuredImplantableDevices(@Param("partyId") String partyId,
				                                             @Param("visitId") String visitId,
				                                             Pageable pageable);


	List<HealthCareImplantableDevices> findByHealthCareVisitId(String visitId);

}

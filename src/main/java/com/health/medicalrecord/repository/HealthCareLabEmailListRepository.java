package com.health.medicalrecord.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.model.entity.LabEmailList;

public interface HealthCareLabEmailListRepository extends JpaRepository<LabEmailList, String> {
	
	boolean existsByPartyIdFromAndUserLoginId(String partyIdFrom, String userLoginId);
    Optional<LabEmailList> findByLabIdAndPartyIdFrom(String labId, String partyIdFrom);
    // Custom query to return only the necessary fields

    @Query(value = "SELECT LAB_ID, USER_LOGIN_ID, LAB_NAME, CONTACT_NUMBER, COUNTRY_CODE, MOBILE_COUNTRY_CODE " +
            "FROM LAB_EMAIL_LIST " +
            "WHERE PARTY_ID_FROM = :partyIdFrom " +
            "AND (" +
            "     REPLACE(REPLACE(REPLACE(LAB_NAME, ' ', ''), '(', ''), ')', '') LIKE CONCAT('%', :searchString, '%') " +
            "     OR LOWER(USER_LOGIN_ID) LIKE LOWER(CONCAT( :searchString, '%')) " +
            "     OR REPLACE(REPLACE(REPLACE(CONTACT_NUMBER, ' ', ''), '(', ''), ')', '') LIKE CONCAT( :searchString, '%') " +
            ") " +
            "ORDER BY LAB_ID DESC",
           nativeQuery = true)
    List<Object[]> findLabContactsByPartyIdFrom(@Param("partyIdFrom") String partyIdFrom,
                                               @Param("searchString") String searchString);  
    @Query("""
    	    SELECT
    	        l.labName,
    	        l.userLoginId,
    	        l.contactNumber,
    	        l.countryCode,
    	        l.mobileCountryCode
    	    FROM LabEmailList l
    	    JOIN LabEmailAssign a ON l.labId = a.labId
    	    WHERE a.healthCareVisitId = :visitId
    	""")
    	List<Object[]> findLabEmailInfoByVisitId(@Param("visitId") String visitId);

    	@Query("""
    		    SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END
    		    FROM LabEmailList e
    		    WHERE LOWER(e.userLoginId) = LOWER(:email)
    		      AND e.partyIdFrom = :partyIdFrom
    		      AND (:labId IS NULL OR e.labId <> :labId)
    		""")
    		boolean existsByEmailAndPartyId(@Param("email") String email,
    		                                 @Param("partyIdFrom") String partyIdFrom,
    		                                 @Param("labId") String labId);

		@Query("""
		    SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END
		    FROM LabEmailList e
		    WHERE e.contactNumber = :contactNumber
		      AND e.partyIdFrom = :partyIdFrom
		      AND (:labId IS NULL OR e.labId <> :labId)
		""")
		boolean existsByPhoneAndPartyId(@Param("contactNumber") String contactNumber,
		                                @Param("partyIdFrom") String partyIdFrom,
		                                @Param("labId") String labId);
		
		@Query("""
			    SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END
			    FROM LabEmailList e
			    WHERE e.labName = :labName
			      AND e.partyIdFrom = :partyIdFrom
			      AND (:labId IS NULL OR e.labId <> :labId)
			""")
	    boolean existsByLabNameAndPartyId(@Param("labName") String labName,
			                              @Param("partyIdFrom") String partyIdFrom,
			                              @Param("labId") String labId);


}

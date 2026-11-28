package com.health.common.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.Privilege;

@Repository
public interface AuthorizationRepository extends JpaRepository<Privilege, String> {

    @Query(value = """
        SELECT 
            CASE 
                WHEN pp.PRIVILEGE_ID IS NULL THEN 'PLAN_DENIED'
                WHEN rp.PRIVILEGE_ID IS NULL THEN 'ROLE_DENIED'
                ELSE 'ALLOWED'
            END 
        FROM PRIVILEGES p
        LEFT JOIN PLAN_PRIVILEGE pp ON p.PRIVILEGE_ID = pp.PRIVILEGE_ID AND pp.PLAN_NAME = :userPlan
        LEFT JOIN ROLE_PRIVILEGE rp ON p.PRIVILEGE_ID = rp.PRIVILEGE_ID AND rp.ROLE_NAME = :userRole
        WHERE p.PRIVILEGE_NAME = :action
    """, nativeQuery = true)
    Optional<String> checkAuthorization(@Param("action") String action, 
                                        @Param("userPlan") String userPlan, 
                                        @Param("userRole") String userRole);
    
    @Query(value = """
		SELECT CASE 
		    WHEN EXISTS (
		        SELECT 1 
		        FROM PRIVILEGES p
		        INNER JOIN PLAN_PRIVILEGE pp ON p.PRIVILEGE_ID = pp.PRIVILEGE_ID AND pp.PLAN_NAME = :userPlan
		        INNER JOIN ROLE_PRIVILEGE rp ON p.PRIVILEGE_ID = rp.PRIVILEGE_ID AND rp.ROLE_NAME = :userRole
		        WHERE p.PRIVILEGE_NAME LIKE :action
		    ) 
		    THEN 1 
		    ELSE 0 
		END
    """, nativeQuery = true)
	int checkAccess(@Param("action") String action, 
	                @Param("userPlan") String userPlan, 
	                @Param("userRole") String userRole);
    
    @Query(value = """
	    SELECT DISTINCT P.PRIVILEGE_NAME
	    FROM PRIVILEGES P
	    JOIN PLAN_PRIVILEGE PP ON P.PRIVILEGE_ID = PP.PRIVILEGE_ID AND PP.PLAN_NAME = :userPlan
	    JOIN ROLE_PRIVILEGE RP ON P.PRIVILEGE_ID = RP.PRIVILEGE_ID AND RP.ROLE_NAME = :userRole
	    WHERE P.PRIVILEGE_NAME NOT LIKE 'CREATE\\\\_%' ESCAPE '\\\\'
	       OR NOT EXISTS (
	           SELECT 1 
	           FROM PRIVILEGES P2
	           JOIN PLAN_PRIVILEGE PP2 ON P2.PRIVILEGE_ID = PP2.PRIVILEGE_ID AND PP2.PLAN_NAME = :userPlan
	           JOIN ROLE_PRIVILEGE RP2 ON P2.PRIVILEGE_ID = RP2.PRIVILEGE_ID AND RP2.ROLE_NAME = :userRole
	           WHERE P2.PRIVILEGE_NAME = CONCAT('EDIT_', SUBSTRING(P.PRIVILEGE_NAME, 8))
	       )
	    """, nativeQuery = true)
	List<String> findAllPrivileges(@Param("userPlan") String userPlan, 
	                               @Param("userRole") String userRole);
    
}
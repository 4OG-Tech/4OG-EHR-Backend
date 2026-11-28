package com.health.admin.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.Party;

@Repository
public interface AdminCommonRepository extends JpaRepository<Party, String> {


    @Query(value = """
            SELECT P.PARTY_ID, P.FIRST_NAME, P.LAST_NAME
            FROM PERSON P
            WHERE EXISTS (
                SELECT 1 FROM PARTY_ROLE PR
                WHERE PR.PARTY_ID = P.PARTY_ID
                  AND PR.ROLE_TYPE_ID IN ('DOCTOR', 'HOSPITAL-USER', 'HOSPITAL-OWNER', 'HOSPITAL-ADMIN')
            )
            AND (:search IS NULL
                 OR CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :search, '%')
                 OR P.PARTY_ID LIKE CONCAT('%', :search, '%')
                 OR EXISTS (
                     SELECT 1 FROM USER_LOGIN U
                     WHERE U.PARTY_ID = P.PARTY_ID
                       AND U.USER_LOGIN_ID LIKE CONCAT('%', :search, '%')
                 ))
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> searchDoctors(@Param("search") String search);

    @Query(value = """
            SELECT P.PARTY_ID, P.FIRST_NAME, P.LAST_NAME
            FROM PERSON P
            WHERE EXISTS (
                SELECT 1 FROM PARTY_ROLE PR
                WHERE PR.PARTY_ID = P.PARTY_ID
                  AND PR.ROLE_TYPE_ID = 'PATIENT'
            )
            AND (:search IS NULL
                 OR CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :search, '%')
                 OR P.PARTY_ID LIKE CONCAT('%', :search, '%')
                 OR EXISTS (
                     SELECT 1 FROM USER_LOGIN U
                     WHERE U.PARTY_ID = P.PARTY_ID
                       AND U.USER_LOGIN_ID LIKE CONCAT('%', :search, '%')
                 ))
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> searchPatients(@Param("search") String search);
    

    @Query(value = """
            SELECT DISTINCT PG.PARTY_ID AS partyId, PG.GROUP_NAME AS groupName
            FROM PARTY_GROUP PG
            WHERE PG.GROUP_NAME IS NOT NULL AND PG.GROUP_NAME != ''
              AND EXISTS (
                  SELECT 1 FROM PARTY_ROLE PR
                  WHERE PR.PARTY_ID = PG.PARTY_ID
                    AND PR.ROLE_TYPE_ID IN ('HOSPITAL', 'HOSPITAL-OWNER')
              )
              AND (:search IS NULL
                   OR PG.GROUP_NAME LIKE CONCAT('%', :search, '%')
                   OR PG.PARTY_ID LIKE CONCAT(:search, '%'))
            ORDER BY PG.GROUP_NAME
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> searchOrganizations(@Param("search") String search);
    
}

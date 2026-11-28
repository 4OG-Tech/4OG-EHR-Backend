package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.DescriptionS;

@Repository
public interface DescriptionSRepository extends JpaRepository<DescriptionS, String> {
	
	// PROBLEM & FAMILY HISTORY
	@Query(value = "SELECT DISTINCT 'SNOMED_CT' AS codeType, D.CONCEPTID AS codeId, D.TERM AS description, '0.00' AS price " +
	        "FROM DESCRIPTION_S D " +
	        "WHERE MATCH(D.TERM, D.CONCEPTID) AGAINST (:search IN BOOLEAN MODE) " +
	        "AND MATCH(D.TERM) AGAINST ('\"(disorder)\" \"(finding)\"' IN BOOLEAN MODE) " +
	        "LIMIT 15", nativeQuery = true)
	List<MedicalCodeDTO> searchProblemOrFamilyHistory(@Param("search") String search);

	// PROCEDURE
	@Query(value = "SELECT DISTINCT 'SNOMED' AS codeType, D.CONCEPTID AS codeId, D.TERM AS description, '0.00' AS price " +
	        "FROM DESCRIPTION_S D " +
	        "WHERE MATCH(D.CONCEPTID, D.TERM) AGAINST (:search IN BOOLEAN MODE) " +
	        "AND D.TERM LIKE '%(procedure)' " +
	        "AND D.ACTIVE = '1' " +
	        "LIMIT 15", nativeQuery = true)
	List<MedicalCodeDTO> searchSnomedProcedure(@Param("search") String search);
	
	// STATUS
//	@Query(value = "SELECT 'SNOMED_CT' AS codeType, D.CONCEPTID AS codeId, D.TERM AS description, '0.00' AS price " +
//	        "FROM DESCRIPTION_S D " +
//	        "WHERE MATCH(D.CONCEPTID, D.TERM) AGAINST (:search IN BOOLEAN MODE) " +
//	        "AND D.TERM LIKE '%(finding)' " +
//	        "AND D.ACTIVE = '1' " +
//	        "LIMIT 15", nativeQuery = true)
//	List<MedicalCodeDTO> searchStatus(@Param("search") String search);
	
	@Query(value = "SELECT DISTINCT 'SNOMED_CT' AS codeType, D.CONCEPTID AS codeId, D.TERM AS description, '0.00' AS price " +
	        "FROM DESCRIPTION_S D " +
	        "WHERE D.ACTIVE = '1' " +
	        "AND  MATCH (D.CONCEPTID,D.TERM) AGAINST (:search IN BOOLEAN MODE) " + 
	        "AND D.TERM LIKE '%(finding)' " +
	        "LIMIT 15", nativeQuery = true)
	List<MedicalCodeDTO> searchStatus(@Param("search") String search);

	
	@Query(value = "SELECT  TERM FROM DESCRIPTION_S WHERE CONCEPTID = :id AND TERM LIKE '%(procedure)' LIMIT 1", nativeQuery = true)
	String findShortDesBySnomedId(@Param("id") String id);

	// ALLERGY
	@Query(value = "SELECT DISTINCT 'FOOD_ALLERGY' AS codeType, D.CONCEPTID AS codeId, D.TERM AS description, '0.00' AS price " +
	        "FROM DESCRIPTION_S D " +
	        "WHERE D.CONCEPTID IN ( " +
	        "    SELECT SOURCEID FROM RELATIONSHIP_S " +
	        "    WHERE DESTINATIONID = '406465008' AND TYPEID = '116680003' " +
	        ") " +
	        "AND (MATCH(D.TERM) AGAINST (:search IN BOOLEAN MODE) " +
	        "     OR D.CONCEPTID LIKE CONCAT('%', :search, '%')) " +
	        "AND D.TYPEID = '900000000000003001' " +
	        "LIMIT 15", nativeQuery = true)
	List<MedicalCodeDTO> searchFoodAllergy(@Param("search") String search);

	boolean existsByConceptId(String conceptId);
	
	
	@Query(value = """
		    SELECT DISTINCT
		        'SNOMED' AS codeType,
		        conceptid AS codeId,
		        term AS description,
		        '0' AS price,
		        NULL AS procedureCode
		    FROM DESCRIPTION_S
		    WHERE 
		        (conceptid LIKE CONCAT('%', :searchString, '%') OR term LIKE CONCAT('%', :searchString, '%'))
		        AND conceptid IN (
		            '39579001','57676002','49727002','422587007','271825005','64531003','162386003',
		            '65124004','267036007','271807003','95388000','68235000','68962001','271795006',
		            '25064002','247472004','386661006','43724002','14669001','248490000','9826008',
		            '56018004','48867003','29857009','288939007','404640003','278528006','361137007',
		            '418290006','419045004','3424008','421262002','422400008'
		        )
		        AND typeid = '900000000000003001'
		    GROUP BY conceptid, term
		""", nativeQuery = true)
		List<MedicalCodeDTO> findAllergyReaction(@Param("searchString") String searchString);



	
}
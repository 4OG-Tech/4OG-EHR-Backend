package com.health.patient.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.health.util.Utils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class PatientSearchAndFilterRepository {

    private final EntityManager entityManager;

//    public Page<Object[]> findAllPatientsWithPaginated(
//            String partyId, String search, String bloodGroup, String maritalStatus, 
//            String birthDate, String createdDate, List<String> problems, List<String> symptoms, String parentId, Pageable pageable) {
//
//    	StringBuilder sql = buildPatientSql(partyId, search, bloodGroup, maritalStatus, birthDate, createdDate, problems, symptoms, parentId, true);
//        Query query = entityManager.createNativeQuery(sql.toString());
//        setParameters(query, partyId, search, bloodGroup, maritalStatus, birthDate, createdDate, problems, symptoms, parentId);
//
//        query.setFirstResult((int) pageable.getOffset());
//        query.setMaxResults(pageable.getPageSize());
//
//        @SuppressWarnings("unchecked")
//        List<Object[]> resultList = query.getResultList();
//        
//        long totalElements = resultList.isEmpty() ? 0L : ((Number) resultList.get(0)[10]).longValue();
//
//        // Remove the total_count from each row before mapping
//        List<Object[]> cleanedList = resultList.stream()
//                .map(row -> Arrays.copyOfRange(row, 0, row.length))
//                .toList();
//
//        return new PageImpl<>(cleanedList, pageable,  totalElements);
//    }
    
//    public List<Object[]> findAllPatientsWithOutPaginated(String partyId, String search, String bloodGroup, String maritalStatus, 
//            String birthDate, String createdDate, List<String> problems, List<String> symptoms, String parentId) {
//
//    	StringBuilder sql = buildPatientSql(partyId, search, bloodGroup, maritalStatus, birthDate, createdDate, problems, symptoms, parentId, false);
//        Query query = entityManager.createNativeQuery(sql.toString());
//        setParameters(query, partyId, search, bloodGroup, maritalStatus, birthDate, createdDate, problems, symptoms, parentId);
//
//        @SuppressWarnings("unchecked")
//        List<Object[]> resultList = query.getResultList();
//        return resultList;
//    }
    
//    private StringBuilder buildPatientSql(String partyId, String search, String bloodGroup, String maritalStatus,
//            String birthDate, String createdDate, List<String> problems, List<String> symptoms, String parentId, boolean isPaginated) {
//
//      StringBuilder sql = new StringBuilder();
//      sql.append("""
//      	    WITH RECURSIVE patient_hierarchy AS (
//      	        SELECT PARTY_ID_TO AS PATIENT_ID
//      	        FROM PARTY_RELATIONSHIP
//      	        WHERE PARTY_ID_FROM = :parentId  
//      	          AND ROLE_TYPE_ID_TO = 'PATIENT'
//      	        UNION 
//      	        SELECT pr.PARTY_ID_TO
//      	        FROM PARTY_RELATIONSHIP pr
//      	        INNER JOIN PARTY_RELATIONSHIP pu 
//      	            ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO 
//      	        WHERE pu.PARTY_ID_FROM = :parentId
//      	          AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'FRONT-OFFICE-USER')  
//      	          AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
//      	    ),
//      	    base_data AS (
//      	        SELECT DISTINCT
//      	    """);
//      
//      if(isPaginated) {
//    	  sql.append("""
//	            p.FIRST_NAME, p.LAST_NAME, p.GENDER, p.BIRTH_DATE, 
//	            p.PARTY_ID, ul.COUNTRY_CODE, ul.PRIMARY_PHONE, 
//	            ppv.TIMESTAMP, ul.USER_LOGIN_ID, py.STATUS_ID
//	  	   """);
//      } else {
//    	  sql.append("""
//	            CASE 
//	  		       WHEN p.PERSONAL_TITLE IS NOT NULL AND p.PERSONAL_TITLE != '' 
//	                 THEN CONCAT(p.PERSONAL_TITLE, '. ', p.FIRST_NAME, ' ', p.LAST_NAME) 
//	  		       ELSE CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME) 
//	  		    END AS fullName,
//	  		    p.GENDER, p.BIRTH_DATE, 
//	            p.PARTY_ID, ul.COUNTRY_CODE, ul.PRIMARY_PHONE, ul.USER_LOGIN_ID, 
//	            addr.ADDRESS1, addr.ADDRESS2, addr.CITY, addr.POSTAL_CODE, 
//	            gc.GEO_NAME AS country, gs.GEO_NAME AS state, ppv.TIMESTAMP
//	  	   """);
//      }
//      
//      sql.append("""
//	        FROM PERSON p
//	        INNER JOIN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) ph 
//	            ON p.PARTY_ID = ph.PATIENT_ID  
//	        LEFT JOIN (
//	            SELECT VISITED_PARTY_ID, TIMESTAMP 
//	            FROM PARTY_PROFILE_VISITED 
//	            WHERE VISITED_BY_PARTY_ID = :partyId
//	        ) ppv ON p.PARTY_ID = ppv.VISITED_PARTY_ID
//	        INNER JOIN USER_LOGIN ul ON p.PARTY_ID = ul.PARTY_ID
//	        INNER JOIN PARTY py ON p.PARTY_ID = py.PARTY_ID
//            LEFT JOIN (
//            SELECT pcm.PARTY_ID, tn.CONTACT_NUMBER
//            FROM PARTY_CONTACT_MECH pcm
//            JOIN TELECOM_NUMBER tn 
//              ON pcm.CONTACT_MECH_ID = tn.CONTACT_MECH_ID
//            ) tel 
//              ON tel.PARTY_ID = p.PARTY_ID
//	   """);
//      
//      if(!isPaginated) {
//    	  sql.append("""
//    	    LEFT JOIN (
//            SELECT pcm.PARTY_ID, pa.ADDRESS1, pa.ADDRESS2, pa.CITY, pa.POSTAL_CODE, 
//                   pa.COUNTRY_GEO_ID, pa.STATE_PROVINCE_GEO_ID
//            FROM PARTY_CONTACT_MECH pcm
//            JOIN POSTAL_ADDRESS pa 
//              ON pcm.CONTACT_MECH_ID = pa.CONTACT_MECH_ID
//            ) addr 
//            ON addr.PARTY_ID = p.PARTY_ID
//	  	    LEFT JOIN GEO gc ON addr.COUNTRY_GEO_ID = gc.GEO_ID 
//	  	    LEFT JOIN GEO gs ON addr.STATE_PROVINCE_GEO_ID = gs.GEO_ID
//  	  	""");
//      }
//      
//      sql.append("""
//	  	        WHERE 1=1
//	  	""");
//
//      	// === Dynamic Filters ===
//      	if (!Utils.isEmpty(search)) {
//      	    sql.append("""
//      	        AND (
//      	            (MATCH(tel.CONTACT_NUMBER) AGAINST (:searchPhrase IN BOOLEAN MODE))
//      	            OR (MATCH(ul.PRIMARY_PHONE, ul.MOBILE_NUMBER) AGAINST (:searchPhrase IN BOOLEAN MODE))
//      	            OR (MATCH(p.FIRST_NAME, p.LAST_NAME, p.MEMBER_ID) AGAINST (:searchPhrase IN BOOLEAN MODE))
//      	            OR (MATCH(ul.USER_LOGIN_ID) AGAINST (:searchPhrase IN BOOLEAN MODE))
//      	            OR ul.USER_LOGIN_ID LIKE :searchPattern
//      	            OR tel.CONTACT_NUMBER LIKE :searchPattern
//      	            OR ul.PRIMARY_PHONE LIKE :searchPattern
//      	            OR ul.MOBILE_NUMBER LIKE :searchPattern
//      	            OR p.FIRST_NAME LIKE :searchPattern
//      	            OR p.LAST_NAME LIKE :searchPattern
//      	            OR CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME) LIKE :searchPattern
//      	            OR p.MEMBER_ID LIKE :searchPattern
//      	        )
//      	    """);
//      	}
//
//      	if (!Utils.isEmpty(birthDate)) {
//      	    sql.append(" AND p.BIRTH_DATE = :birthDate");
//      	}
//
//      	if (!Utils.isEmpty(createdDate)) {
//      	    sql.append("""
//      	        AND EXISTS (
//      	            SELECT 1 FROM PARTY 
//      	            WHERE p.PARTY_ID = PARTY.PARTY_ID 
//      	            AND DATE(CREATED_DATE) BETWEEN :createdDateStart AND :createdDateEnd
//      	        )
//      	    """);
//      	}
//
//      	if (!Utils.isEmpty(maritalStatus)) {
//      	    sql.append(" AND p.MARITAL_STATUS IN (:maritalStatus)");
//      	}
//
//      	if (!Utils.isEmpty(bloodGroup)) {
//      	    sql.append("""
//      	        AND EXISTS (
//      	            SELECT 1 FROM PATIENT pat 
//      	            WHERE p.PARTY_ID = pat.PARTY_ID 
//      	            AND BLOOD_GROUP_ID IN (:bloodGroup)
//      	        )
//      	    """);
//      	}
//
//      	if (!Utils.isEmpty(problems)) {
//      	    sql.append(" AND (");
//      	    for (int i = 0; i < problems.size(); i++) {
//      	        if (i > 0) sql.append(" AND ");
//      	        sql.append("""
//  	        	    EXISTS (
//  	        	        SELECT 1 FROM HEALTH_CARE_DIAGNOSIS hcd 
//  	        	        WHERE p.PARTY_ID = hcd.PARTY_ID
//  	        	        AND (
//  	        	            hcd.ICD10_CM_ID IN :problem""" + i + " " + """
//  	        	            OR hcd.SNOMED_CT IN :problem""" + i + " " + """
//  	        	            OR hcd.SHORT_DESCRIPTION = :problem""" + i + """
//  	        	        )
//  	        	    )
//  	        	""");
//      	    }
//      	    sql.append(") ");
//      	}
//
//      	if (!Utils.isEmpty(symptoms)) {
//      	    sql.append(" AND (");
//      	    for (int i = 0; i < symptoms.size(); i++) {
//      	        if (i > 0) sql.append(" AND ");
//      	        sql.append("""
//      	            EXISTS (
//      	                SELECT 1 FROM HEALTH_CARE_SYMPTOM hcs 
//      	                WHERE p.PARTY_ID = hcs.PARTY_ID
//      	                AND (
//      	                    hcs.ICD10_CM_ID = :symptom""" + i + " " + """
//      	                    OR hcs.SHORT_DESCRIPTION = :symptom""" + i + """
//      	                )
//      	            )
//      	        """);
//      	    }
//      	    sql.append(") ");
//      	}
//
//      	// Close the base_data CTE and query from it
//      	sql.append("""
//      	    )
//      	    SELECT *,
//      	           (SELECT COUNT(*) FROM base_data) AS total_count
//      	    FROM base_data
//      	    ORDER BY COALESCE(TIMESTAMP, '1970-01-01') DESC
//      	""");
//        return sql;
//    }
//
//    private void setParameters(Query query, String partyId, String search, String bloodGroup, String maritalStatus, 
//            String birthDate, String createdDate, List<String> problems, List<String> symptoms, String parentId) {
//		
//    	query.setParameter("parentId", parentId);
//		query.setParameter("partyId", partyId);
//			
//		if (!Utils.isEmpty(search)) {
//			query.setParameter("searchPhrase", "\"" + search.trim().replace(".", " ") + "\"");
//			query.setParameter("searchPattern", "%" + search.trim() + "%"); 
//		}
//		if (!Utils.isEmpty(birthDate)) {
//			query.setParameter("birthDate", birthDate);
//		}
//		if (!Utils.isEmpty(createdDate)) {
//			query.setParameter("createdDateStart", createdDate);
//			query.setParameter("createdDateEnd", createdDate);
//		}
//		if (!Utils.isEmpty(maritalStatus)) {
//			query.setParameter("maritalStatus", maritalStatus.substring(0, 1).toUpperCase());
//		}
//		if (!Utils.isEmpty(bloodGroup)) {
//			query.setParameter("bloodGroup", bloodGroup);
//		}
//		if (!Utils.isEmpty(problems)) {
//		    for (int i = 0; i < problems.size(); i++) {
//		        query.setParameter("problem" + i, problems.get(i));
//		    }
//		}
//		if (!Utils.isEmpty(symptoms)) {
//		    for (int i = 0; i < symptoms.size(); i++) {
//		        query.setParameter("symptom" + i, symptoms.get(i));
//		    }
//		}
//	}
    
    public List<Object[]> findAllPatientsWithOutPaginated(String partyId, String search, String bloodGroup, String maritalStatus,
            String birthDate, String createdDate, List<String> problemsICD, List<String> problemsSNOMED, List<String> problemsFreeText,
            List<String> symptomsICD, List<String> symptomsFreeText, String parentId, String sort, List<String> gender, String archive, List<String> labels) {

    	StringBuilder sql = buildPatientSql(partyId, search, bloodGroup, maritalStatus, birthDate, createdDate, problemsICD,
    			problemsSNOMED, problemsFreeText, symptomsICD, symptomsFreeText, parentId, false, sort, gender, archive, labels);
        Query query = entityManager.createNativeQuery(sql.toString());
        setParameters(query, partyId, search, bloodGroup, maritalStatus, birthDate, createdDate, parentId, gender, labels);

        @SuppressWarnings("unchecked")
        List<Object[]> resultList = query.getResultList();
        return resultList;
    }
    
    public Page<Object[]> findAllPatientsWithPaginated(String partyId, String search, String bloodGroup, String maritalStatus,
            String birthDate, String createdDate, List<String> problemsICD, List<String> problemsSNOMED, List<String> problemsFreeText,
            List<String> symptomsICD, List<String> symptomsFreeText, String parentId, Pageable pageable, String sort, List<String> gender, String archive, List<String> labels) {

    	StringBuilder sql = buildPatientSql(partyId, search, bloodGroup, maritalStatus, birthDate, createdDate, problemsICD,
    			problemsSNOMED, problemsFreeText, symptomsICD, symptomsFreeText, parentId, true, sort, gender, archive, labels);
    	Query query = entityManager.createNativeQuery(sql.toString());
    	setParameters(query, partyId, search, bloodGroup, maritalStatus, birthDate, createdDate, parentId, gender, labels);		
		query.setFirstResult((int) pageable.getOffset());
		query.setMaxResults(pageable.getPageSize());
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultList = query.getResultList();

		long totalElements = 0L;
		if (!resultList.isEmpty()) {
		    Object[] firstRow = resultList.get(0);
		    Object totalObj = firstRow[firstRow.length - 1]; // last column
		    totalElements = totalObj != null ? ((Number) totalObj).longValue() : 0L;
		}

		//long totalElements = resultList.isEmpty() ? 0L : ((Number) resultList.get(0)[10]).longValue();
		
		// Remove the total_count from each row before mapping
		List<Object[]> cleanedList = resultList.stream()
		      .map(row -> Arrays.copyOfRange(row, 0, row.length))
		      .toList();
		
		return new PageImpl<>(cleanedList, pageable,  totalElements);
	}
    
    private StringBuilder buildPatientSql(String partyId, String search, String bloodGroup, String maritalStatus,
            String birthDate, String createdDate, List<String> problemsICD, List<String> problemsSNOMED, List<String> problemsFreeText,
            List<String> symptomsICD, List<String> symptomsFreeText, String parentId, boolean isPaginated, String sort, List<String> gender, String archive, List<String> labels) {

      StringBuilder sql = new StringBuilder();
      sql.append("""
      	    WITH RECURSIVE patient_hierarchy AS (
      	        SELECT PARTY_ID_TO AS PATIENT_ID
      	        FROM PARTY_RELATIONSHIP
      	        WHERE PARTY_ID_FROM = :parentId
      	          AND ROLE_TYPE_ID_TO = 'PATIENT'
      	        UNION
      	        SELECT pr.PARTY_ID_TO
      	        FROM PARTY_RELATIONSHIP pr
      	        INNER JOIN PARTY_RELATIONSHIP pu
      	            ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO
      	        WHERE pu.PARTY_ID_FROM = :parentId
      	          AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'FRONT-OFFICE-USER')
      	          AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
      	    ),
      	    base_data AS (
      	        SELECT DISTINCT
      	    """);
      
      if(isPaginated) {
    	  sql.append("""
	            p.FIRST_NAME, p.LAST_NAME, p.GENDER, p.BIRTH_DATE, 
	            p.PARTY_ID, ul.COUNTRY_CODE, ul.PRIMARY_PHONE, 
	            ppv.TIMESTAMP, ul.USER_LOGIN_ID, py.STATUS_ID
	  	   """);
      } else {
    	  sql.append("""
	            CASE 
	  		       WHEN p.PERSONAL_TITLE IS NOT NULL AND p.PERSONAL_TITLE != '' 
	                 THEN CONCAT(p.PERSONAL_TITLE, '. ', p.FIRST_NAME, ' ', p.LAST_NAME) 
	  		       ELSE CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME) 
	  		    END AS fullName,
	  		    p.GENDER, p.BIRTH_DATE, 
	            p.PARTY_ID, ul.COUNTRY_CODE, ul.PRIMARY_PHONE, ul.USER_LOGIN_ID, 
	            addr.ADDRESS1, addr.ADDRESS2, addr.CITY, addr.POSTAL_CODE, 
	            gc.GEO_NAME AS country, gs.GEO_NAME AS state, ppv.TIMESTAMP
	  	   """);
      }
      
      sql.append("""
	        FROM PERSON p
	        INNER JOIN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) ph 
	            ON p.PARTY_ID = ph.PATIENT_ID  
	        LEFT JOIN (
	            SELECT VISITED_PARTY_ID, TIMESTAMP 
	            FROM PARTY_PROFILE_VISITED 
	            WHERE VISITED_BY_PARTY_ID = :partyId
	        ) ppv ON p.PARTY_ID = ppv.VISITED_PARTY_ID
	        INNER JOIN USER_LOGIN ul ON p.PARTY_ID = ul.PARTY_ID
	        INNER JOIN PARTY py ON p.PARTY_ID = py.PARTY_ID
	        INNER JOIN PATIENT pt ON p.PARTY_ID = pt.PARTY_ID
            LEFT JOIN (
            SELECT pcm.PARTY_ID, tn.CONTACT_NUMBER
            FROM PARTY_CONTACT_MECH pcm
            JOIN TELECOM_NUMBER tn 
              ON pcm.CONTACT_MECH_ID = tn.CONTACT_MECH_ID
            ) tel 
              ON tel.PARTY_ID = p.PARTY_ID
	   """);
      
      if(!isPaginated) {
    	  sql.append("""
    	    LEFT JOIN (
            SELECT pcm.PARTY_ID, pa.ADDRESS1, pa.ADDRESS2, pa.CITY, pa.POSTAL_CODE, 
                   pa.COUNTRY_GEO_ID, pa.STATE_PROVINCE_GEO_ID
            FROM PARTY_CONTACT_MECH pcm
            JOIN POSTAL_ADDRESS pa 
              ON pcm.CONTACT_MECH_ID = pa.CONTACT_MECH_ID
            ) addr 
            ON addr.PARTY_ID = p.PARTY_ID
	  	    LEFT JOIN GEO gc ON addr.COUNTRY_GEO_ID = gc.GEO_ID 
	  	    LEFT JOIN GEO gs ON addr.STATE_PROVINCE_GEO_ID = gs.GEO_ID
  	  	""");
      }
      
      sql.append("""
	  	        WHERE 1=1
	  	        AND (pt.PATIENT_TYPE IS NULL OR pt.PATIENT_TYPE = '' OR pt.PATIENT_TYPE = 'OUT' OR pt.PATIENT_TYPE = 'OLD_IN')
	  	""");

      	// === Dynamic Filters ===
      	if (!Utils.isEmpty(search)) {
      	    sql.append("""
      	        AND (
      	            (MATCH(tel.CONTACT_NUMBER) AGAINST (:searchPhrase IN BOOLEAN MODE))
      	            OR (MATCH(ul.PRIMARY_PHONE, ul.MOBILE_NUMBER) AGAINST (:searchPhrase IN BOOLEAN MODE))
      	            OR (MATCH(p.FIRST_NAME, p.LAST_NAME, p.MEMBER_ID) AGAINST (:searchPhrase IN BOOLEAN MODE))
      	            OR (MATCH(ul.USER_LOGIN_ID) AGAINST (:searchPhrase IN BOOLEAN MODE))
      	            OR ul.USER_LOGIN_ID LIKE :searchPattern
      	            OR tel.CONTACT_NUMBER LIKE :searchPattern
      	            OR ul.PRIMARY_PHONE LIKE :searchPattern
      	            OR ul.MOBILE_NUMBER LIKE :searchPattern
      	            OR p.FIRST_NAME LIKE :searchPattern
      	            OR p.LAST_NAME LIKE :searchPattern
      	            OR CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME) LIKE :searchPattern
      	            OR p.MEMBER_ID LIKE :searchPattern
      	        )
      	    """);
      	}

      	if (!Utils.isEmpty(birthDate)) {
      	    sql.append(" AND p.BIRTH_DATE = :birthDate");
      	}

      	if (!Utils.isEmpty(createdDate)) {
      	    sql.append("""
      	        AND EXISTS (
      	            SELECT 1 FROM PARTY 
      	            WHERE p.PARTY_ID = PARTY.PARTY_ID 
      	            AND DATE(CREATED_DATE) BETWEEN :createdDateStart AND :createdDateEnd
      	        )
      	    """);
      	}

      	if (!Utils.isEmpty(maritalStatus)) {
      	    sql.append(" AND p.MARITAL_STATUS IN (:maritalStatus)");
      	}

      	if (!Utils.isEmpty(bloodGroup)) {
      	    sql.append("""
      	        AND EXISTS (
      	            SELECT 1 FROM PATIENT pat 
      	            WHERE p.PARTY_ID = pat.PARTY_ID 
      	            AND BLOOD_GROUP_ID IN (:bloodGroup)
      	        )
      	    """);
      	}
      	
      	if (!Utils.isEmpty(gender)) {
      	    sql.append(" AND p.GENDER IN (:gender)");
      	}

      	// Labels filter
      	if (!Utils.isEmpty(labels)) {
      	    sql.append("""
      	        AND EXISTS (
      	            SELECT 1 FROM MODULE_LABEL ml
      	            JOIN PARTY_LABEL pl ON ml.LABEL_ID = pl.LABEL_ID
      	            WHERE ml.MODULE_ASSIGN_ID = p.PARTY_ID
      	            AND ml.MODULE = 'PERSON'
      	            AND pl.MODULE = 'PERSON'
      	            AND pl.LABEL IN (:labels)
      	        )
      	    """);
      	}

      	// Archive filter
      	if (!Utils.isEmpty(archive)) {
      	    if ("archived".equalsIgnoreCase(archive)) {
      	        sql.append(" AND p.ARCHIVE_PATIENT = 1");
      	    } else if ("all".equalsIgnoreCase(archive)) {
      	    } else {
      	        sql.append(" AND (p.ARCHIVE_PATIENT IS NULL OR p.ARCHIVE_PATIENT = '' OR p.ARCHIVE_PATIENT = 0)");
      	    }
      	} else {
      	    sql.append(" AND (p.ARCHIVE_PATIENT IS NULL OR p.ARCHIVE_PATIENT = '' OR p.ARCHIVE_PATIENT = 0)");
      	}

      	if(!Utils.isEmpty(problemsICD) || !Utils.isEmpty(problemsSNOMED) ||!Utils.isEmpty(problemsFreeText) ) {
      		
      		if(!Utils.isEmpty(symptomsICD) || !Utils.isEmpty(symptomsFreeText)) {
      			sql.append(" AND (EXISTS ( \n");
      		} else {
      			sql.append(" AND EXISTS ( \n");
      		}
      		    
      		    sql.append( "        SELECT 1 \n"
      		        + "        FROM HEALTH_CARE_DIAGNOSIS hcd \n"
      		        + "        WHERE p.PARTY_ID = hcd.PARTY_ID \n");

      		    int problemsICDSize = problemsICD != null ? problemsICD.size() : 0;
      		    int problemsSNOMEDSize = problemsSNOMED != null ? problemsSNOMED.size() : 0;
      		    int problemsFreeTextSize = problemsFreeText != null ? problemsFreeText.size() : 0;
      		    
      		    String problemsICDs = problemsICD != null ? problemsICD.stream().map(code -> "'" + code + "'").collect(Collectors.joining(", ")) : "";
      		    String problemsSNOMEDs = problemsSNOMED != null ? problemsSNOMED.stream().map(code -> "'" + code + "'").collect(Collectors.joining(", ")) : "";
      		    
		      	if (!Utils.isEmpty(problemsICD) || !Utils.isEmpty(problemsSNOMED)) {
		      		if(problemsICDSize > 0 && problemsSNOMEDSize > 0){
				    	sql.append("		AND		( hcd.ICD10_CM_ID IN (" + problemsICDs + ") \n");
				    	sql.append("		OR		hcd.SNOMED_CT IN (" + problemsSNOMEDs + ")  \n");
				    }else if(problemsICDSize > 0 && problemsSNOMEDSize < 1){
				    	sql.append("		AND		( hcd.ICD10_CM_ID IN (" + problemsICDs + ") \n");
				    }else if(problemsICDSize < 1 && problemsSNOMEDSize > 0){
				    	sql.append("	    AND 	( hcd.SNOMED_CT IN (" + problemsSNOMEDs + ")  \n");
				    }
		      	}
	
			    if(!Utils.isEmpty(problemsFreeText) && problemsFreeTextSize > 0){
			    	if(problemsICDSize > 0 || problemsSNOMEDSize > 0) {
			    		sql.append( " OR ( ");
			    	}else {
			    		sql.append(" AND ( ");
			    	}
			    	
			    	String ftlQuery =" hcd.SHORT_DESCRIPTION LIKE  ";
			    	
	                 for(int j = 0; j < problemsFreeTextSize;j++){
	                 	 if(problemsFreeTextSize == 1){
	                 		sql.append(ftlQuery + "'%"+problemsFreeText.get(j)+"%'");
	                 	 }else{
	                 		 if((problemsFreeTextSize-1) == j){
	                 			sql.append(ftlQuery + "'%"+problemsFreeText.get(j)+"%'");
	                 		 }else{
	                 			sql.append(ftlQuery + "'%"+problemsFreeText.get(j)+"%'"+  " OR "); 
	                 		 }
	                 	 }                         	
	                 }
	                if(problemsICDSize > 0 || problemsSNOMEDSize > 0) {
	                	sql.append(" ) ");
				    	} 
	                sql.append( " ) ");
			  }else {
				  sql.append(" ) ");
			  }
			sql.append(" ) ");
      	}

      	
      	if(!Utils.isEmpty(symptomsICD) || !Utils.isEmpty(symptomsFreeText)) {
      		if(!Utils.isEmpty(problemsICD) || !Utils.isEmpty(problemsSNOMED) ||!Utils.isEmpty(problemsFreeText)) {
      			sql.append(" OR EXISTS ( \n");
      		} else {
      			sql.append(" AND EXISTS ( \n");
      		}
  		    sql.append("   SELECT 1 \n"
  		        + "   FROM HEALTH_CARE_SYMPTOM hcs \n"
  		        + "   WHERE p.PARTY_ID = hcs.PARTY_ID \n");

  		    int symptomsICDSize = symptomsICD != null ? symptomsICD.size() : 0;
  		    int symptomsFreeTextSize = symptomsFreeText != null ? symptomsFreeText.size() : 0;
  		    
  		    String symptomsICDs = symptomsICD != null ? symptomsICD.stream().map(code -> "'" + code + "'").collect(Collectors.joining(", ")) : "";
  		    
      		if(!Utils.isEmpty(symptomsICD)){
		    	sql.append("		AND		( hcs.ICD10_CM_ID IN (" + symptomsICDs + ") \n");
		    }

		    if(!Utils.isEmpty(symptomsFreeText) && symptomsFreeTextSize > 0){
		    	if(symptomsICDSize > 0) {
		    		sql.append( " OR ( ");
		    	}else {
		    		sql.append(" AND ( ");
		    	}
		    	
		    	String ftlQuery =" hcs.SHORT_DESCRIPTION LIKE  ";
		    	
                 for(int j = 0; j < symptomsFreeTextSize; j++){
                 	 if(symptomsFreeTextSize == 1){
                 		sql.append(ftlQuery + "'%"+symptomsFreeText.get(j)+"%'");
                 	 }else{
                 		 if((symptomsFreeTextSize-1) == j){
                 			sql.append(ftlQuery + "'%"+symptomsFreeText.get(j)+"%'");
                 		 }else{
                 			sql.append(ftlQuery + "'%"+symptomsFreeText.get(j)+"%'"+  " OR "); 
                 		 }
                 	 }                         	
                 }
                if(symptomsICDSize > 0) {
                	sql.append(" ) ");
			    	} 
                sql.append( " ) ");
			 }else {
				sql.append(" ) ");
			 }
		    
		    sql.append(" ) ");
		    
		    if(!Utils.isEmpty(problemsICD) || !Utils.isEmpty(problemsSNOMED) ||!Utils.isEmpty(problemsFreeText)) {
		    	sql.append(" ) ");
		    }
	  	}

      	// Close the base_data CTE and query from it
      	sql.append("""
      	    )
      	    SELECT *,
      	           (SELECT COUNT(*) FROM base_data) AS total_count
      	    FROM base_data 
      	""");
      	
      	if (!Utils.isEmpty(sort)) {
      	    if ("asc".equalsIgnoreCase(sort)) {
      	        if (isPaginated) {
      	            sql.append(" ORDER BY CONCAT(FIRST_NAME, ' ', LAST_NAME) ASC ");
      	        } else {
      	            sql.append(" ORDER BY fullName ASC ");
      	        }
      	    } else if ("desc".equalsIgnoreCase(sort)) {
      	        if (isPaginated) {
      	            sql.append(" ORDER BY CONCAT(FIRST_NAME, ' ', LAST_NAME) DESC ");
      	        } else {
      	            sql.append(" ORDER BY fullName DESC ");
      	        }
      	    } else {
      	        sql.append(" ORDER BY COALESCE(TIMESTAMP, '1970-01-01') DESC ");
      	    }
      	} else {
      	    sql.append(" ORDER BY COALESCE(TIMESTAMP, '1970-01-01') DESC ");
      	}
      	
        return sql;
    }

    private void setParameters(Query query, String partyId, String search, String bloodGroup, String maritalStatus,
            String birthDate, String createdDate, String parentId, List<String> gender, List<String> labels) {

    	query.setParameter("parentId", parentId);
		query.setParameter("partyId", partyId);

		if (!Utils.isEmpty(search)) {
			query.setParameter("searchPhrase", "\"" + search.trim().replace(".", " ") + "\"");
			query.setParameter("searchPattern", "%" + search.trim() + "%");
		}
		if (!Utils.isEmpty(birthDate)) {
			query.setParameter("birthDate", birthDate);
		}
		if (!Utils.isEmpty(createdDate)) {
			query.setParameter("createdDateStart", createdDate);
			query.setParameter("createdDateEnd", createdDate);
		}
		if (!Utils.isEmpty(maritalStatus)) {
			query.setParameter("maritalStatus", maritalStatus.substring(0, 1).toUpperCase());
		}
		if (!Utils.isEmpty(bloodGroup)) {
			query.setParameter("bloodGroup", bloodGroup);
		}
		if (!Utils.isEmpty(gender)) {
			query.setParameter("gender", gender);
		}
		if (!Utils.isEmpty(labels)) {
			query.setParameter("labels", labels);
		}
		
//		if (!Utils.isEmpty(problems)) {
//		    for (int i = 0; i < problems.size(); i++) {
//		        query.setParameter("problem" + i, problems.get(i));
//		    }
//		}
//		if (!Utils.isEmpty(symptoms)) {
//		    for (int i = 0; i < symptoms.size(); i++) {
//		        query.setParameter("symptom" + i, symptoms.get(i));
//		    }
//		}
	}
    
    public List<Object[]> findAllPatients(String partyId, String search, String parentId) {

        StringBuilder sql = new StringBuilder();
        sql.append("""
            WITH RECURSIVE patient_hierarchy AS (
                SELECT PARTY_ID_TO AS PATIENT_ID
                FROM PARTY_RELATIONSHIP
                WHERE PARTY_ID_FROM = :parentId  
                AND ROLE_TYPE_ID_TO = 'PATIENT'
                
                UNION
                
                SELECT pr.PARTY_ID_TO
                FROM PARTY_RELATIONSHIP pr
                INNER JOIN PARTY_RELATIONSHIP pu 
                    ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO 
                WHERE pu.PARTY_ID_FROM = :parentId
                AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'FRONT-OFFICE-USER')  
                AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
            )
            SELECT DISTINCT
                CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME), ul.USER_LOGIN_ID, p.PARTY_ID, ppv.TIMESTAMP
            FROM PERSON p
            INNER JOIN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) ph ON p.PARTY_ID = ph.PATIENT_ID  
            LEFT JOIN (SELECT VISITED_PARTY_ID, LAST_UPDATED_STAMP as TIMESTAMP 
                       FROM PARTY_PROFILE_VISITED WHERE VISITED_BY_PARTY_ID = :partyId) ppv 
                       ON p.PARTY_ID = ppv.VISITED_PARTY_ID
            INNER JOIN USER_LOGIN ul ON p.PARTY_ID = ul.PARTY_ID
            INNER JOIN PARTY py ON p.PARTY_ID = py.PARTY_ID
            LEFT JOIN PARTY_CONTACT_MECH pcm ON p.PARTY_ID = pcm.PARTY_ID
            LEFT JOIN (
            SELECT pcm.PARTY_ID, tn.CONTACT_NUMBER
            FROM PARTY_CONTACT_MECH pcm
            JOIN TELECOM_NUMBER tn 
              ON pcm.CONTACT_MECH_ID = tn.CONTACT_MECH_ID
            ) tel 
              ON tel.PARTY_ID = p.PARTY_ID
            WHERE 1=1
        """);

        // Dynamic Filters
        if (!Utils.isEmpty(search)) {
            sql.append("""
                AND (
                    (MATCH(p.FIRST_NAME, p.LAST_NAME, p.MEMBER_ID) AGAINST (:searchPhrase IN BOOLEAN MODE))
                    OR (MATCH(ul.USER_LOGIN_ID) AGAINST (:searchPhrase IN BOOLEAN MODE))
                    OR TRIM(REPLACE(tel.CONTACT_NUMBER, ' ', '')) LIKE TRIM(REPLACE(:searchPattern, ' ', '')) 
                    OR TRIM(REPLACE(ul.PRIMARY_PHONE, ' ', '')) LIKE TRIM(REPLACE(:searchPattern, ' ', '')) 
                    OR TRIM(REPLACE(ul.MOBILE_NUMBER, ' ', '')) LIKE TRIM(REPLACE(:searchPattern, ' ', '')) 
                    OR ul.USER_LOGIN_ID LIKE :searchPattern
                    OR p.FIRST_NAME LIKE :searchPattern
                    OR p.LAST_NAME LIKE :searchPattern
                    OR CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME) LIKE :searchPattern
                    OR p.MEMBER_ID LIKE :searchPattern
                )
            """);
        }

        sql.append(" ORDER BY COALESCE(ppv.TIMESTAMP, '1970-01-01') DESC LIMIT 0, 10");
        
        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("parentId", parentId);
		query.setParameter("partyId", partyId);
			
		if (!Utils.isEmpty(search)) {
			query.setParameter("searchPhrase", "\"" + search.trim().replace(".", " ") + "\"");
			query.setParameter("searchPattern", "%" + search.trim() + "%"); 
		}

        @SuppressWarnings("unchecked")
        List<Object[]> resultList = query.getResultList();

        return resultList;
    }
    
    public List<Object[]> findAllProblems(String search, String parentId) {

        StringBuilder sql = new StringBuilder();
        sql.append("""
            WITH RECURSIVE patient_hierarchy AS (
			    SELECT PARTY_ID_TO AS PATIENT_ID
			    FROM PARTY_RELATIONSHIP
			    WHERE PARTY_ID_FROM = :parentId
			    AND ROLE_TYPE_ID_TO = 'PATIENT'
			
			    UNION ALL
			
			    SELECT pr.PARTY_ID_TO
			    FROM PARTY_RELATIONSHIP pr
			    INNER JOIN PARTY_RELATIONSHIP pu 
			        ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO 
			    WHERE pu.PARTY_ID_FROM = :parentId
			    AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'FRONT-OFFICE-USER')  
			    AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
			)
			
			SELECT 
		        SHORT_DESCRIPTION AS shortDescription,  
		        CASE 
		            WHEN ICD10_CM_ID IS NOT NULL AND ICD10_CM_ID != '' THEN ICD10_CM_ID 
		            WHEN SNOMED_CT IS NOT NULL AND SNOMED_CT != '' THEN SNOMED_CT 
		            ELSE NULL  
		        END AS codeId,  
		        CASE  
		            WHEN ICD10_CM_ID IS NOT NULL AND ICD10_CM_ID != '' THEN 'ICD10' 
		            WHEN SNOMED_CT IS NOT NULL AND SNOMED_CT != '' THEN 'SNOMED'  
		            ELSE NULL 
		        END AS codeType,
		        MAX(FROM_DATE) AS latestFromDate
		    FROM HEALTH_CARE_DIAGNOSIS
		    WHERE 
        """);

        if (!Utils.isEmpty(search)) {
            sql.append("""
                (
                    UPPER(ICD10_CM_ID) LIKE UPPER(:search)  
                    OR UPPER(SHORT_DESCRIPTION) LIKE UPPER(:search)  
                    OR UPPER(SNOMED_CT) LIKE UPPER(:search)  
                    OR UPPER(DESCRIPTION) LIKE UPPER(:search) 
                ) AND 
            """);
        }

        sql.append("""
    	    PARTY_ID IN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) 
    	    GROUP BY SHORT_DESCRIPTION, codeId, codeType
    	    ORDER BY latestFromDate DESC
    	    LIMIT 0, 10
    	""");
        
        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("parentId", parentId);
			
		if (!Utils.isEmpty(search)) {
			query.setParameter("search", "%" + search.trim() + "%"); 
		}

        @SuppressWarnings("unchecked")
        List<Object[]> resultList = query.getResultList();

        return resultList;
    }
    
//    public List<Object[]> findAllSymptoms(String search, String parentId) {
//        String recursiveCte = """
//            WITH RECURSIVE patient_hierarchy AS (
//                SELECT PARTY_ID_TO AS PATIENT_ID
//                FROM PARTY_RELATIONSHIP
//                WHERE PARTY_ID_FROM = :parentId
//                AND ROLE_TYPE_ID_TO = 'PATIENT'
//                
//                UNION ALL
//                
//                SELECT pr.PARTY_ID_TO
//                FROM PARTY_RELATIONSHIP pr
//                INNER JOIN PARTY_RELATIONSHIP pu 
//                    ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO 
//                WHERE pu.PARTY_ID_FROM = :parentId
//                AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'FRONT-OFFICE-USER')  
//                AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
//            )
//            
//            SELECT 
//		        SHORT_DESCRIPTION AS shortDescription,  
//		        CASE 
//		            WHEN ICD10_CM_ID IS NOT NULL AND ICD10_CM_ID != '' THEN ICD10_CM_ID 
//		            ELSE NULL  
//		        END AS codeId,  
//		        CASE  
//		            WHEN ICD10_CM_ID IS NOT NULL AND ICD10_CM_ID != '' THEN 'ICD10' 
//		            ELSE NULL 
//		        END AS codeType,
//		        MAX(FROM_DATE) AS latestFromDate
//		    FROM HEALTH_CARE_SYMPTOM
//		    WHERE 
//        """;
//
//        // Query 1 (ICD codes)
//        StringBuilder sql1 = new StringBuilder(recursiveCte);
//
//        if (!Utils.isEmpty(search)) {
//            sql1.append("""
//                (
//                    UPPER(ICD10_CM_ID) LIKE UPPER(:search) 
//                    OR UPPER(SHORT_DESCRIPTION) LIKE UPPER(:search)
//                ) AND 
//            """);
//        }
//
//        sql1.append("""
//    	    PARTY_ID IN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) 
//    	    GROUP BY SHORT_DESCRIPTION, codeId, codeType
//    	    ORDER BY latestFromDate DESC
//    	    LIMIT 0, 10
//        """);
//
//        Query query1 = entityManager.createNativeQuery(sql1.toString());
//        query1.setParameter("parentId", parentId);
//        if (!Utils.isEmpty(search)) {
//            query1.setParameter("search", "%" + search.trim() + "%");
//        }
//
//        @SuppressWarnings("unchecked")
//        List<Object[]> resultList = query1.getResultList();
//
////        // Query 2 (free text symptoms)
////        StringBuilder sql2 = new StringBuilder(recursiveCte);
////        sql2.append("""
////            SELECT 
////                DESCRIPTION AS shortDescription,
////                NULL        AS icd10,
////                NULL        AS codeType,
////                CURRENT_TIMESTAMP AS createdOn
////            FROM HEALTH_CARE_SYMPTOM 
////            WHERE 
////        """);
////
////        if (!Utils.isEmpty(search)) {
////            sql2.append("""
////                UPPER(DESCRIPTION) LIKE UPPER(:search)
////                AND 
////            """);
////        }
////
////        sql2.append("""
////            DESCRIPTION IN (
////                SELECT DISTINCT DESCRIPTION 
////                FROM HEALTH_CARE_SYMPTOM 
////                WHERE PARTY_ID IN (
////                    SELECT DISTINCT PATIENT_ID FROM patient_hierarchy
////                )
////                AND ICD10_CM_ID = ''
////                AND TRIM(DESCRIPTION) != ''
////            )
////            LIMIT 5
////        """);
////
////        Query query2 = entityManager.createNativeQuery(sql2.toString());
////        query2.setParameter("parentId", parentId);
////        if (!Utils.isEmpty(search)) {
////            query2.setParameter("search", "%" + search.trim() + "%");
////        }
////
////        @SuppressWarnings("unchecked")
////        List<Object[]> resultList2 = query2.getResultList();
//
//        return resultList;
//    }
    
    public List<Object[]> findAllSymptoms(String search, String parentId) {
        StringBuilder sql = new StringBuilder();
        sql.append("""
            WITH RECURSIVE patient_hierarchy AS (
                SELECT PARTY_ID_TO AS PATIENT_ID
                FROM PARTY_RELATIONSHIP
                WHERE PARTY_ID_FROM = :parentId
                AND ROLE_TYPE_ID_TO = 'PATIENT'
                
                UNION ALL
                
                SELECT pr.PARTY_ID_TO
                FROM PARTY_RELATIONSHIP pr
                INNER JOIN PARTY_RELATIONSHIP pu 
                    ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO 
                WHERE pu.PARTY_ID_FROM = :parentId
                AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'FRONT-OFFICE-USER')  
                AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
            )
            SELECT 
                shortDescription, 
                codeId, 
                codeType, 
                latestFromDate
            FROM (
                SELECT 
                    SHORT_DESCRIPTION AS shortDescription,  
                    ICD10_CM_ID AS codeId,  
                    'ICD10' AS codeType,
                    MAX(FROM_DATE) AS latestFromDate
                FROM HEALTH_CARE_SYMPTOM
                WHERE PARTY_ID IN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy)
                AND ICD10_CM_ID IS NOT NULL 
                AND ICD10_CM_ID != ''
                AND LENGTH(TRIM(ICD10_CM_ID)) > 0
        """);

        if (!Utils.isEmpty(search)) {
            sql.append("""
                AND (UPPER(ICD10_CM_ID) LIKE UPPER(:search) OR UPPER(SHORT_DESCRIPTION) LIKE UPPER(:search))
            """);
        }

        sql.append("""
                GROUP BY SHORT_DESCRIPTION, ICD10_CM_ID
                
                UNION ALL
                
                SELECT 
                    SHORT_DESCRIPTION AS shortDescription,  
                    NULL AS codeId,  
                    NULL AS codeType,
                    MAX(FROM_DATE) AS latestFromDate
                FROM HEALTH_CARE_SYMPTOM
                WHERE PARTY_ID IN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy)
                AND (ICD10_CM_ID IS NULL OR ICD10_CM_ID = '' OR LENGTH(TRIM(ICD10_CM_ID)) = 0)
                AND SHORT_DESCRIPTION IS NOT NULL
                AND TRIM(SHORT_DESCRIPTION) != ''
                AND LENGTH(TRIM(SHORT_DESCRIPTION)) > 0
        """);

        if (!Utils.isEmpty(search)) {
            sql.append("""
                AND UPPER(SHORT_DESCRIPTION) LIKE UPPER(:search)
            """);
        }

        sql.append("""
                GROUP BY SHORT_DESCRIPTION
            ) AS combined_results
            ORDER BY latestFromDate DESC 
            LIMIT 0, 15
        """);

        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("parentId", parentId);
        
        if (!Utils.isEmpty(search)) {
            query.setParameter("search", "%" + search.trim() + "%");
        }

        @SuppressWarnings("unchecked")
        List<Object[]> resultList = query.getResultList();

        return resultList;
    }
    
}

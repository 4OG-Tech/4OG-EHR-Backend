package com.health.medicalrecord.repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.RelationshipS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Map;

public interface SigCodeRepository extends JpaRepository<RelationshipS, String> {

    @Query(value = "" +
            "SELECT DISTINCT HCD.SIG_DIRECTIONS AS sigCode " +
            "FROM HEALTH_CARE_DRUG HCD " +
            "JOIN HEALTH_CARE_DELIVERY HD ON HD.HEALTH_CARE_DELIVERY_ID = HCD.HEALTH_CARE_DELIVERY_ID " +
            "JOIN HEALTH_CARE_VISIT HV ON HV.HEALTH_CARE_VISIT_ID = HD.HEALTH_CARE_VISIT_ID " +
            "WHERE HV.DOCTOR_PARTY_ID = :doctorPartyId " +
            "AND ( " +
            "  MATCH (HCD.DRUG_NAME, HCD.SIG_DIRECTIONS) AGAINST (:searchQuery IN BOOLEAN MODE) " +
            "  OR UPPER(HCD.SIG_DIRECTIONS) LIKE UPPER(:likeQuery) " +
            ") " +
            "LIMIT 25",
            nativeQuery = true)
    List<Map<String, Object>>  getSigDirectionsFromDrug(
        @Param("doctorPartyId") String doctorPartyId,
        @Param("searchQuery") String searchQuery,
        @Param("likeQuery") String likeQuery
    );

    @Query(value = "" +
            "SELECT DISTINCT ds.term AS sigCode " +
            "FROM RELATIONSHIP_S t1 " +
            "JOIN RELATIONSHIP_S t2 ON t2.destinationid = t1.sourceid " +
            "JOIN RELATIONSHIP_S t3 ON t3.destinationid = t2.sourceid " +
            "JOIN DESCRIPTION_S ds ON ds.conceptid = t3.sourceid " +
            "WHERE t1.destinationid = :destinationId " +
            "AND ds.term LIKE %:search% " +
            "LIMIT 25",
            nativeQuery = true)
    List<Map<String, Object>> getSigDirections(
        @Param("destinationId") String destinationId,
        @Param("search") String search
    );
}

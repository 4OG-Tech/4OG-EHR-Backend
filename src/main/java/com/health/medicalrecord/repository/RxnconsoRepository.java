package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.Rxnconso;

@Repository
public interface RxnconsoRepository extends JpaRepository<Rxnconso, String> {

//    @Query(value = 
//        "SELECT 'medication' AS type, " +
//        "'FREE-TEXT' AS codeType, " +
//        "d.RXNORM AS codeId, " +
//        "d.SHORT_DESCRIPTION AS description, " +
//        "MAX(d.STRENGTH) AS strength, " +
//        "MAX(d.SIG_DIRECTIONS) AS sigCode, " +
//        "MAX(d.DISP_QUANTITY) AS dispQuantity, " +
//        "'' AS price " +
//        "FROM HEALTH_CARE_DRUG d " +
//        "JOIN HEALTH_CARE_DELIVERY hd ON d.HEALTH_CARE_DELIVERY_ID = hd.HEALTH_CARE_DELIVERY_ID " +
//        "JOIN HEALTH_CARE_VISIT hv ON hd.HEALTH_CARE_VISIT_ID = hv.HEALTH_CARE_VISIT_ID " +
//        "WHERE hv.DOCTOR_PARTY_ID = :doctorPartyId " +
//        "AND (MATCH(d.SHORT_DESCRIPTION) AGAINST(:fullTextSearch IN BOOLEAN MODE) " +
//        "OR d.RXNORM LIKE CONCAT(:search, '%')) " +
//        "GROUP BY d.SHORT_DESCRIPTION, d.RXNORM " +
//        "ORDER BY d.SHORT_DESCRIPTION " +
//        "LIMIT 2", 
//        nativeQuery = true)
//    List<MedicalCodeDTO> searchFromHealthCareDrug(@Param("fullTextSearch") String fullTextSearch,
//                                                  @Param("search") String search,
//                                                  @Param("doctorPartyId") String doctorPartyId);

    @Query(value = 
        "SELECT 'medication' AS type, " +
        "'MEDICATION CODE' AS codeType, " +
        "HC.DRUG_CODE AS codeId, " +
        "P.DESCRIPTION AS description, " +
        "HC.STRENGTH AS strength, " +
        "'' AS sigCode, " +
        "'' AS dispQuantity, " +
        "P.FIXED_AMOUNT AS price " +
        "FROM HOSPITAL_DRUG_CODE HC " +
        "JOIN PRODUCT P ON HC.PRODUCT_ID = P.PRODUCT_ID " +
        "WHERE HC.HOSPITAL_PARTY_ID = :hospitalPartyId " +
        "AND (" +
        "  P.DESCRIPTION LIKE CONCAT('%', :search, '%') " +
        "  OR HC.DRUG_CODE LIKE CONCAT('%', :search, '%') " +
        "  OR MATCH(P.DESCRIPTION) AGAINST(:fullTextSearch IN BOOLEAN MODE) " +
        "  OR MATCH(HC.DRUG_CODE) AGAINST(:fullTextSearch IN BOOLEAN MODE)" +
        ") " +
        "LIMIT 3", 
        nativeQuery = true)
    List<MedicalCodeDTO> searchFromHospitalDrugCode(@Param("search") String search,
    												@Param("fullTextSearch") String fullTextSearch,
                                                    @Param("hospitalPartyId") String hospitalPartyId);

    @Query(value = 
        "SELECT 'medication' AS type, " +
        "MAX(S.SAB) AS codeType, " +
        "MAX(R.CODE) AS codeId, " +
        "MAX(R.STR) AS description, " +
        "MAX(S.ATV) AS strength, " +
        "'' AS sigCode, " +
        "'' AS dispQuantity, " +
        "'0.00' AS price " +
        "FROM RXNCONSO R " +
        "JOIN RXNSAT S ON R.RXCUI = S.RXCUI " +
        "WHERE S.ATN LIKE '%STRENGTH%' " +
        "AND R.TTY IN ('SBD', 'SCD', 'GPCK', 'BPCK', 'SBDF', 'SCDF', 'SCDG', 'BN', 'GN') " +
        "AND R.SAB = 'RXNORM' " +
        "AND ( " +
        "     R.STR LIKE CONCAT(:search, '%') " +
        "  OR R.CODE LIKE CONCAT(:search, '%') " +
        "  OR MATCH(R.STR, R.CODE) AGAINST(:fullTextSearch IN BOOLEAN MODE) " +
        ") " +
        "GROUP BY R.RXCUI " +
        "LIMIT 20", 
        nativeQuery = true)
    List<MedicalCodeDTO> searchFromRxNorm(@Param("search") String search,@Param("fullTextSearch") String fullTextSearch);
}

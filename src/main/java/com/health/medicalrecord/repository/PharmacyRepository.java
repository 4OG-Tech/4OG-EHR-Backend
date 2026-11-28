package com.health.medicalrecord.repository;

import com.health.medicalrecord.dto.PharmacyDTO;
import com.health.model.entity.AuxiliaryUserLogin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PharmacyRepository extends JpaRepository<AuxiliaryUserLogin, Long> {

    @Query(value = """
        SELECT 
            AX.PARTY_ID AS userPartyId,
            AX.AUXILIARY_USER_NAME AS pharmacyName,
            AX.USER_LOGIN_ID AS userLoginId,
            UL.MOBILE_NUMBER AS primaryPhone,
            UL.COUNTRY_CODE AS mobileCountryCode
        FROM AUXILIARY_USER_LOGIN AX
        JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = AX.PARTY_ID
        JOIN PERSON P ON AX.PARTY_ID = P.PARTY_ID
        JOIN USER_LOGIN UL ON AX.PARTY_ID = UL.PARTY_ID
        JOIN PARTY PT ON AX.PARTY_ID = PT.PARTY_ID
        WHERE AX.PARENT_PARTY_ID = :parentPartyId
          AND PR.ROLE_TYPE_ID_TO = 'PHARMACY-USER'
          AND PT.STATUS_ID = 'PARTY_ACTIVATED'
          AND AX.PARTY_ID IS NOT NULL
        """, nativeQuery = true)
    List<PharmacyDTO> findPharmaciesByParentPartyId(@Param("parentPartyId") String parentPartyId);
}

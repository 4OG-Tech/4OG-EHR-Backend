package com.health.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.Eprescribing;

@Repository
public interface AdminEprescribingRepository extends JpaRepository<Eprescribing, String> {

    Optional<Eprescribing> findByPartyId(String partyId);

    @Query("SELECT e.partyRole FROM Eprescribing e WHERE e.partyId = :partyId")
    String findPartyRoleByPartyId(@Param("partyId") String partyId);

    @Modifying
    @Transactional
    @Query("UPDATE Eprescribing e SET e.ePrescribingStatus = :status WHERE e.partyId = :partyId")
    int updateEprescribingStatusByPartyId(@Param("status") String status, @Param("partyId") String partyId);

    @Modifying
    @Transactional
    @Query("UPDATE Eprescribing e SET e.epcsStatus = :epcsStatus WHERE e.partyId = :partyId")
    int updateEpcsStatusByPartyId(@Param("epcsStatus") String epcsStatus, @Param("partyId") String partyId);

    @Modifying
    @Transactional
    @Query("UPDATE Eprescribing e SET e.upgradeToEpcs = :upgradeToEpcs WHERE e.partyId = :partyId")
    int updateUpgradeToEpcsByPartyId(@Param("upgradeToEpcs") String upgradeToEpcs, @Param("partyId") String partyId);

    @Modifying
    @Transactional
    int deleteByPartyId(String partyId);
}

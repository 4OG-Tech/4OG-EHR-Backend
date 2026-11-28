package com.health.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.admin.dto.AdminEprescribingCredentialsDTO;
import com.health.model.entity.ChcEprescribingUser;

@Repository
public interface AdminChcEprescribingUserRepository extends JpaRepository<ChcEprescribingUser, String> {

    @Query("""
            SELECT new com.health.admin.dto.AdminEprescribingCredentialsDTO(u.userName, u.pw, u.objectId, u.epcsPin)
            FROM ChcEprescribingUser u
            WHERE u.party.partyId = :partyId
            """)
    AdminEprescribingCredentialsDTO findCredentialsByPartyId(@Param("partyId") String partyId);

    Optional<ChcEprescribingUser> findByPartyPartyId(String partyId);

    @Modifying
    @Transactional
    @Query("""
            UPDATE ChcEprescribingUser u
            SET u.userName = :userName, u.pw = :pw, u.objectId = :objectId, u.epcsPin = :epcsPin
            WHERE u.party.partyId = :partyId
            """)
    int updateCredentialsByPartyId(@Param("userName") String userName,
                                   @Param("pw") String pw,
                                   @Param("objectId") String objectId,
                                   @Param("epcsPin") String epcsPin,
                                   @Param("partyId") String partyId);

    @Modifying
    @Transactional
    @Query("UPDATE ChcEprescribingUser u SET u.ePrescribingStatus = :status WHERE u.party.partyId = :partyId")
    int updateStatusByPartyId(@Param("status") String status, @Param("partyId") String partyId);
}

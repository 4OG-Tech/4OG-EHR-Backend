package com.health.external.repository;

import com.health.external.dto.EPrescribingUserCredentialsDTO;
import com.health.model.entity.ChcEprescribingUser;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface ChcEPrescribingUserRepository extends JpaRepository<ChcEprescribingUser, String> {
    @Query("""
            SELECT new com.health.external.dto.EPrescribingUserCredentialsDTO(u.userName, u.pw, u.objectId)
            FROM ChcEprescribingUser u
            WHERE u.party.partyId = :partyId
        """)
        EPrescribingUserCredentialsDTO findByPartyId(@Param("partyId") String partyId);
}

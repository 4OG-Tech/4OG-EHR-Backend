package com.health.messages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.health.model.entity.MessageParty;

@Repository
public interface MessagePartyRepository extends JpaRepository<MessageParty, String> {
}

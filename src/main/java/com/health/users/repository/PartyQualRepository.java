package com.health.users.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.health.model.entity.PartyQual;

public interface PartyQualRepository extends JpaRepository<PartyQual, String> {
}
package com.health.subscription.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.CancelledUser;

@Repository
public interface CancelledUserRepository extends JpaRepository<CancelledUser, String> {
}



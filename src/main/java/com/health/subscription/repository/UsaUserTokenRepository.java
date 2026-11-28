package com.health.subscription.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.health.model.entity.UsaUserToken;

@Repository
public interface UsaUserTokenRepository extends JpaRepository<UsaUserToken, String> {
}

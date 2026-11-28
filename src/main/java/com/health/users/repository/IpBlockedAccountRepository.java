package com.health.users.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.IpBlockedAccount;

@Repository
public interface IpBlockedAccountRepository extends JpaRepository<IpBlockedAccount, String> {
    // Custom query to find by IP address
	Optional<IpBlockedAccount> findByIpAddress(String ipAddress);
}
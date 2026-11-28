package com.health.users.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.UserRole;

import jakarta.transaction.Transactional;

/**
 * Repository interface for the UserLogin entity.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, String> {
	
	@Modifying
    @Transactional
    @Query("DELETE FROM UserRole ur WHERE ur.userPartyId = :userPartyId")
    void deleteByUserPartyId(@Param("userPartyId") String userPartyId);
}

package com.health.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.AdminUserList;

/**
 * Repository for AdminUserList entity
 * Provides database operations for admin user list management
 */
@Repository
public interface AdminUserListRepository extends JpaRepository<AdminUserList, String> {

    /**
     * Find admin user by login ID (email)
     */
    Optional<AdminUserList> findByUserLoginId(String userLoginId);

    /**
     * Find admin user by login ID with active status
     */
    @Query("SELECT a FROM AdminUserList a WHERE a.userLoginId = :userLoginId")
    Optional<AdminUserList> findActiveByUserLoginId(@Param("userLoginId") String userLoginId);

    /**
     * Check if admin user exists by login ID
     */
    boolean existsByUserLoginId(String userLoginId);

    /**
     * Check if admin user exists and is authorized
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM AdminUserList a WHERE a.userLoginId = :userLoginId")
    boolean existsAuthorizedByUserLoginId(@Param("userLoginId") String userLoginId);
}

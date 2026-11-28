package com.health.users.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.UserLoginSecurityGroup;
import com.health.model.entity.UserLoginSecurityGroupIdCK;

import org.springframework.transaction.annotation.Transactional;

@Repository
public interface UserLoginSecurityGroupRepository extends JpaRepository<UserLoginSecurityGroup, UserLoginSecurityGroupIdCK> {

    @Modifying
    @Transactional
    @Query("UPDATE UserLoginSecurityGroup u SET u.id.userLoginId = :newUserLoginId WHERE u.id.userLoginId = :oldUserLoginId")
    void updateUserLoginIdByUserLoginId(@Param("newUserLoginId") String newUserLoginId, @Param("oldUserLoginId") String oldUserLoginId);
}


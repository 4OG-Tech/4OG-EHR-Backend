package com.health.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.RoleType;

@Repository
public interface RoleTypeRepository extends JpaRepository<RoleType, String> 
{

	Optional<RoleType> findByRoleTypeId(String roleTypeId);
	
}

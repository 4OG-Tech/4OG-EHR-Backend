package com.health.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ContactMechType;

@Repository
public interface ContactMechTypeRepository extends JpaRepository<ContactMechType, String> 
{
	Optional<ContactMechType> findByContactMechTypeId(String contactMechTypeId);
}

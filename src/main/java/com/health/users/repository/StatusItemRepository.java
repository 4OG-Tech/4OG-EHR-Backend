package com.health.users.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.model.entity.StatusItem;

public interface StatusItemRepository extends JpaRepository <StatusItem, String> {

	Optional<StatusItem>  findByStatusId(String statusId);
}

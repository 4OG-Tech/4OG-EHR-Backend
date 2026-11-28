package com.health.users.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.health.model.entity.ComplimentaryUsersPerPlan;

public interface ComplimentaryUsersPerPlanRepository extends JpaRepository<ComplimentaryUsersPerPlan, Long> {
}
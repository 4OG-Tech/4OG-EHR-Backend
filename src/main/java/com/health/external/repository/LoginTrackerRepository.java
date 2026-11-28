package com.health.external.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.LoginTracker;

@Repository
public interface LoginTrackerRepository extends JpaRepository<LoginTracker, Integer> {

}
package com.health.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.DataResource;

@Repository
public interface DataResourceRepository extends JpaRepository<DataResource, String> {
}

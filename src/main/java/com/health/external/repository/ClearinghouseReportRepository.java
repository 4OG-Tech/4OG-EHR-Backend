package com.health.external.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.model.entity.ClearinghouseReport;

public interface ClearinghouseReportRepository extends JpaRepository<ClearinghouseReport, String> {

    boolean existsByReportName(String reportName);
}

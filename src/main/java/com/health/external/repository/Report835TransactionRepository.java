package com.health.external.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.model.entity.Report835Transaction;

public interface Report835TransactionRepository extends JpaRepository<Report835Transaction, String> {

    List<Report835Transaction> findByReportId(String reportId);

    boolean existsByReportId(String reportId);
}

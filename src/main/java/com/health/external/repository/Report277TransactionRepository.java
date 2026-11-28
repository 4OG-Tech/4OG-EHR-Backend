package com.health.external.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.model.entity.Report277Transaction;

public interface Report277TransactionRepository extends JpaRepository<Report277Transaction, String> {

    List<Report277Transaction> findByReportId(String reportId);

    boolean existsByReportId(String reportId);
}

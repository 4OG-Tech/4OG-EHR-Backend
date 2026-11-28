package com.health.patient.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.model.entity.PatientAlternateContact;

public interface PatientAlternateContactRepository extends JpaRepository<PatientAlternateContact, String> {

}

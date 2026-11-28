package com.health.users.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, String> {

}
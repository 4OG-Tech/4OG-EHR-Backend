package com.health.website.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.website.entity.ProductDemoRequest;

@Repository
public interface ProductDemoRequestRepository extends JpaRepository<ProductDemoRequest , String> {

}

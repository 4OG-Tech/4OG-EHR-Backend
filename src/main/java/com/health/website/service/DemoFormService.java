package com.health.website.service;

import org.springframework.stereotype.Service;

import com.health.website.dto.DemoRequestDto;
import com.health.website.entity.ProductDemoRequest;
import com.health.website.repository.ProductDemoRequestRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DemoFormService {
	private final ProductDemoRequestRepository repository;

    public void saveDemoForm(DemoRequestDto dto) {

        // validations
        if (dto.getName() == null || dto.getEmail() == null)
            throw new RuntimeException("Name and Email are required");

        if (dto.getReason().length() > 500)
            throw new RuntimeException("Message exceeds 500 chars");

        ProductDemoRequest req = new ProductDemoRequest();
        req.setCustomerName(dto.getName());
        req.setEmail(dto.getEmail());
        req.setOrganizationName(dto.getOrganization());
        req.setRole(dto.getRole());
        req.setCountry(dto.getCountry());
        req.setMobile(dto.getPhone());
        req.setReason(dto.getReason());

        repository.save(req);
    }
}

package com.health.website.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.website.dto.DemoRequestDto;
import com.health.website.service.DemoFormService;

import org.springframework.beans.factory.annotation.Value;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/website")
@CrossOrigin(origins = "*", allowedHeaders = "*")
@RequiredArgsConstructor
public class DemoFormController {

	@Value("${website.demo.auth-token}")
	private String staticAuthToken;

    private final DemoFormService service;

    @PostMapping("/save-demo-request-form")
    public ResponseEntity<?> saveDemo(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                      @RequestBody DemoRequestDto dto) {

        Map<String, Object> response = new HashMap<>();

        // Token auth
        if (authHeader == null || !authHeader.equals("Bearer " + staticAuthToken)) {
            response.put("status", false);
            response.put("errmsg", "Invalid or missing Authorization token");
            return ResponseEntity.status(401).body(response);
        }

        try {
            service.saveDemoForm(dto);

            response.put("status", true);
            response.put("message", "Demo request saved successfully!");
            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("status", false);
            response.put("errmsg", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

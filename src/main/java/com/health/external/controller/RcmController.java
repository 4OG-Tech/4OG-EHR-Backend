package com.health.external.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.constants.ResponseMessage;
import com.health.external.dto.RcmEnrollmentDto;
import com.health.external.dto.RcmEnrollmentGetDto;
import com.health.external.dto.RcmUserDetailsResponseDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.service.RcmService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/external/rcm")
@RequiredArgsConstructor
public class RcmController {
    
    private final RcmService rcmService;

    @GetMapping("/user-details")
    public ResponseEntity<List<RcmUserDetailsResponseDTO>> getUserDetails(
            @RequestParam(value = "search", required = false) String searchString) {

        List<RcmUserDetailsResponseDTO> details = rcmService.getUserDetails(searchString);
        return ResponseEntity.ok(details);
    }
    
    @PostMapping("/enrollment")
    public ResponseEntity<Object> create(@RequestBody RcmEnrollmentDto dto) {
        rcmService.saveEnrollmentUser(dto);
        return ResponseDTO.gsonResponse(ResponseDTO.created(null, ResponseMessage.SAVE_SUCCESS));
    }
    
    @GetMapping("/users")
    public ResponseEntity<List<RcmEnrollmentGetDto>> getByPartyIdFrom() {
        return ResponseEntity.ok(rcmService.getByPartyIdFrom());
    }    
    
    @DeleteMapping("/{enrollmentId}")
    public ResponseEntity<Void> delete(@PathVariable("enrollmentId") String enrollmentId) {
        boolean deleted = rcmService.deleteEnrollment(enrollmentId);
        return deleted ? ResponseEntity.noContent().build()
                       : ResponseEntity.notFound().build();
    }
     
    @PutMapping("/users/finalize")
    public ResponseEntity<Map<String, Object>> submitForm() {
        Map<String, Object> response = rcmService.rcmFormFinalize();
        return ResponseEntity.ok(response);
    }
    

    
}

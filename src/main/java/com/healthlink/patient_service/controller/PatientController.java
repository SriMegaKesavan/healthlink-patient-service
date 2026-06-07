package com.healthlink.patient_service.controller;

import com.healthlink.patient_service.dto.request.CreatePatientRequest;
import com.healthlink.patient_service.dto.response.HealthSummaryResponse;
import com.healthlink.patient_service.dto.response.PatientResponse;
import com.healthlink.patient_service.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Slf4j
public class PatientController {

    private final PatientService patientService;

    /**
     * Patient views their own complete health summary.
     * Emirates ID comes from the JWT — NOT from the URL.
     * IDOR protection: you cannot see another patient's records.
     */
    @GetMapping("/my-records")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<HealthSummaryResponse> getMyRecords(
            @AuthenticationPrincipal Jwt jwt) {
        log.info("GET /api/patients/my-records — subject={}", jwt.getSubject());
        return ResponseEntity.ok(patientService.getMyHealthSummary(jwt));
    }

    /**
     * Admin registers a new patient in the system.
     */
    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PatientResponse> registerPatient(
            @Valid @RequestBody CreatePatientRequest request) {
        log.info("POST /api/patients/admin/register");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(patientService.createPatient(request));
    }

    /**
     * Lookup by Emirates ID — DOCTOR or ADMIN only.
     */
    @GetMapping("/admin/lookup")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<PatientResponse> lookupPatient(
            @RequestParam String emiratesId) {
        log.info("GET /api/patients/admin/lookup");
        return ResponseEntity.ok(patientService.getPatientByEmiratesId(emiratesId));
    }
}

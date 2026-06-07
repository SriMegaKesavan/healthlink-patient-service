package com.healthlink.patient_service.controller;

import com.healthlink.patient_service.dto.request.IngestRecordRequest;
import com.healthlink.patient_service.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
@Slf4j
public class RecordController {

    private final PatientService patientService;

    /**
     * Hospital EMR pushes FHIR records here.
     * auth-service issues a Client Credentials token to hospital systems.
     * Only HOSPITAL or ADMIN role can call this endpoint.
     */
    @PostMapping("/ingest")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<Map<String, String>> ingestRecord(
            @Valid @RequestBody IngestRecordRequest request) {
        log.info("POST /api/records/ingest — facility={} type={}",
                request.getFacilityId(), request.getResourceType());

        String recordId = patientService.ingestFhirRecord(request);
        return ResponseEntity.ok(Map.of(
                "status", "ingested",
                "recordId", recordId,
                "message", "FHIR record successfully stored"
        ));
    }
}
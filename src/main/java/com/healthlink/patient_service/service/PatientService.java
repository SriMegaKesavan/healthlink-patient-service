package com.healthlink.patient_service.service;

import com.healthlink.patient_service.dto.request.CreatePatientRequest;
import com.healthlink.patient_service.dto.request.IngestRecordRequest;
import com.healthlink.patient_service.dto.response.HealthSummaryResponse;
import com.healthlink.patient_service.dto.response.PatientResponse;
import org.springframework.security.oauth2.jwt.Jwt;

public interface PatientService {
    PatientResponse createPatient(CreatePatientRequest request);
    PatientResponse getPatientByEmiratesId(String emiratesId);
    HealthSummaryResponse getMyHealthSummary(Jwt jwt);     // patient self-service
    String ingestFhirRecord(IngestRecordRequest request);   // hospital ingestion
}
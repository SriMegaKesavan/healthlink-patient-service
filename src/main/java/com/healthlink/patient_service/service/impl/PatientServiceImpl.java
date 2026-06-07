package com.healthlink.patient_service.service.impl;

import com.healthlink.patient_service.document.Condition;
import com.healthlink.patient_service.document.Observation;
import com.healthlink.patient_service.document.PatientRecord;
import com.healthlink.patient_service.dto.request.CreatePatientRequest;
import com.healthlink.patient_service.dto.request.IngestRecordRequest;
import com.healthlink.patient_service.dto.response.AppointmentResponse;
import com.healthlink.patient_service.dto.response.HealthSummaryResponse;
import com.healthlink.patient_service.dto.response.PatientResponse;
import com.healthlink.patient_service.entity.Patient;
import com.healthlink.patient_service.mapper.PatientMapper;
import com.healthlink.patient_service.repository.*;
import com.healthlink.patient_service.service.PatientService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final AuditLogRepository auditLogRepository;
    private final PatientRecordRepository patientRecordRepository;
    private final ObservationRepository observationRepository;
    private final ConditionRepository conditionRepository;
    private final PatientMapper mapper;

    @Override
    @Transactional
    public PatientResponse createPatient(CreatePatientRequest request) {
        log.info("Creating patient — emiratesId={}", maskEmiratesId(request.getEmiratesId()));

        if (patientRepository.existsByEmiratesId(request.getEmiratesId())) {
            throw new IllegalArgumentException("Patient already registered with this Emirates ID");
        }

        Patient saved = patientRepository.save(mapper.toEntity(request));
        log.info("Patient created — id={}", saved.getId());
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientByEmiratesId(String emiratesId) {
        log.debug("Fetching patient — emiratesId={}", maskEmiratesId(emiratesId));

        Patient patient = patientRepository.findByEmiratesId(emiratesId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found"));

        return mapper.toResponse(patient);
    }

    /**
     * Patient self-service — the patient calls this with their own JWT.
     * Emirates ID is extracted from the JWT, NOT from the URL.
     * This prevents IDOR: a patient cannot access another patient's records
     * by changing the ID in the request.
     */
    @Override
    @Transactional(readOnly = true)
    public HealthSummaryResponse getMyHealthSummary(Jwt jwt) {
        // Extract Emirates ID from JWT — this is the IDOR protection
        String emiratesId = jwt.getClaimAsString("emiratesId");
        log.info("Health summary requested — emiratesId={}", maskEmiratesId(emiratesId));

        Patient patient = patientRepository.findByEmiratesId(emiratesId)
                .orElseThrow(() -> new EntityNotFoundException("Patient record not found"));

        List<AppointmentResponse> appointments = appointmentRepository
                .findByPatientIdOrderByAppointmentDateDesc(patient.getId())
                .stream()
                .map(mapper::toAppointmentResponse)
                .collect(Collectors.toList());

        List<Map<String, Object>> observations = observationRepository
                .findByPatientEmiratesIdOrderByEffectiveDateTimeDesc(emiratesId)
                .stream()
                .map(obs -> Map.<String, Object>of(
                        "id", obs.getId(),
                        "code", obs.getCode(),
                        "value", obs.getValueQuantity(),
                        "status", obs.getStatus(),
                        "date", obs.getEffectiveDateTime()
                ))
                .collect(Collectors.toList());

        List<Map<String, Object>> conditions = conditionRepository
                .findByPatientEmiratesIdOrderByRecordedDateDesc(emiratesId)
                .stream()
                .map(cond -> Map.<String, Object>of(
                        "id", cond.getId(),
                        "code", cond.getCode(),
                        "status", cond.getClinicalStatus(),
                        "onset", cond.getOnsetDate()
                ))
                .collect(Collectors.toList());

        return HealthSummaryResponse.builder()
                .patient(mapper.toResponse(patient))
                .appointments(appointments)
                .observations(observations)
                .conditions(conditions)
                .totalRecords(observations.size() + conditions.size() + appointments.size())
                .build();
    }

    /**
     * Hospital EMR pushes FHIR records here.
     * Requires HOSPITAL or ADMIN role (enforced by SecurityConfig).
     */
    @Override
    @Transactional
    public String ingestFhirRecord(IngestRecordRequest request) {
        log.info("FHIR ingestion — facility={} type={} emiratesId={}",
                request.getFacilityId(), request.getResourceType(),
                maskEmiratesId(request.getEmiratesId()));

        return switch (request.getResourceType()) {
            case "Patient" -> ingestPatientRecord(request);
            case "Observation" -> ingestObservation(request);
            case "Condition" -> ingestCondition(request);
            default -> throw new IllegalArgumentException(
                "Unsupported FHIR resource type: " + request.getResourceType());
        };
    }

    private String ingestPatientRecord(IngestRecordRequest req) {
        PatientRecord record = PatientRecord.builder()
                .id("REC-" + req.getEmiratesId().replace("-", "") + "-" + System.currentTimeMillis())
                .facilityId(req.getFacilityId())
                .emiratesId(req.getEmiratesId())
                .name((Map<String, Object>) req.getData().get("name"))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        patientRecordRepository.save(record);
        log.info("FHIR Patient record ingested — id={}", record.getId());
        return record.getId();
    }

    private String ingestObservation(IngestRecordRequest req) {
        Observation obs = Observation.builder()
                .id("OBS-" + System.currentTimeMillis())
                .patientEmiratesId(req.getEmiratesId())
                .facilityId(req.getFacilityId())
                .code((Map<String, Object>) req.getData().get("code"))
                .valueQuantity((Map<String, Object>) req.getData().get("valueQuantity"))
                .status("final")
                .effectiveDateTime(LocalDateTime.now())
                .build();

        observationRepository.save(obs);
        return obs.getId();
    }

    private String ingestCondition(IngestRecordRequest req) {
        Condition cond = Condition.builder()
                .id("COND-" + System.currentTimeMillis())
                .patientEmiratesId(req.getEmiratesId())
                .facilityId(req.getFacilityId())
                .code((Map<String, Object>) req.getData().get("code"))
                .clinicalStatus("active")
                .build();

        conditionRepository.save(cond);
        return cond.getId();
    }

    private String maskEmiratesId(String id) {
        if (id == null) return "null";
        return id.replaceAll("(\\d{3})-(\\d{4})-(\\d{7})-(\\d)", "$1-****-*******-*");
    }
}

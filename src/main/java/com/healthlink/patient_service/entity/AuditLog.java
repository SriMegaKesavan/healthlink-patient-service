package com.healthlink.patient_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * HIPAA requires: every access to patient data must be logged.
 * Who accessed it, what they accessed, when, from where, and whether it succeeded.
 * This table is the legal record. It must NEVER be deleted.
 */
@Entity
@Table(name = "audit_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 100)
    private String userId;          // JWT subject claim

    @Column(name = "user_role", length = 50)
    private String userRole;

    @Column(name = "facility_id", length = 100)
    private String facilityId;

    @Column(nullable = false, length = 100)
    private String action;          // READ_PATIENT, WRITE_RECORD, DELETE, INGEST_FHIR

    @Column(name = "resource_type", length = 50)
    private String resourceType;    // Patient, Observation, Condition, Appointment

    @Column(name = "resource_id", length = 100)
    private String resourceId;      // the specific record accessed

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private Boolean success;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }
}

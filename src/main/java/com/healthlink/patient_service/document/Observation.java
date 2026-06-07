package com.healthlink.patient_service.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.Map;

/** FHIR Observation — vitals and lab results */
@Document(collection = "observations")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Observation {

    @Id
    private String id;             // OBS-2025-001

    private String resourceType = "Observation";

    private String patientEmiratesId;

    private String facilityId;

    // FHIR code: { system: "LOINC", code: "8867-4", display: "Heart rate" }
    private Map<String, Object> code;

    // FHIR value: { value: 72, unit: "beats/min" }
    private Map<String, Object> valueQuantity;

    private String status;         // final, preliminary, amended

    private LocalDateTime effectiveDateTime;

    private String performedBy;    // doctor ID
}

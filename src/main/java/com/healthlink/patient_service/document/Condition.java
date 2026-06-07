package com.healthlink.patient_service.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.util.Map;

/** FHIR Condition — diagnoses */
@Document(collection = "conditions")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Condition {

    @Id
    private String id;             // COND-2025-001

    private String resourceType = "Condition";

    private String patientEmiratesId;

    private String facilityId;

    // FHIR code: { system: "ICD-10", code: "E11", display: "Type 2 Diabetes" }
    private Map<String, Object> code;

    private String clinicalStatus; // active, resolved, inactive

    private LocalDate onsetDate;

    private LocalDate recordedDate;

    private String recordedBy;
}
package com.healthlink.patient_service.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * FHIR Patient resource — stored in MongoDB (simulating Azure Cosmos DB).
 * Schema is flexible because each hospital's EMR sends slightly different structures.
 * This is exactly why NoSQL is used here instead of PostgreSQL.
 */
@Document(collection = "patient_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientRecord {

    @Id
    private String id;              // REC-AE784523-001

    private String resourceType = "Patient";

    private String facilityId;     // which hospital submitted this

    private String emiratesId;     // links to Patient in PostgreSQL

    // FHIR name structure: { family: "Al Mansouri", given: ["Ahmed", "Khalid"] }
    private Map<String, Object> name;

    private String birthDate;

    private String gender;

    // FHIR telecom: [{ system: "phone", value: "+971-50-..." }]
    private List<Map<String, Object>> telecom;

    // FHIR address: [{ city: "Abu Dhabi", country: "AE" }]
    private List<Map<String, Object>> address;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

package com.healthlink.patient_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Map;

@Data
public class IngestRecordRequest {

    @NotBlank(message = "Emirates ID is required")
    private String emiratesId;

    @NotBlank(message = "Facility ID is required")
    private String facilityId;

    @NotBlank(message = "Resource type is required")
    private String resourceType;   // Patient, Observation, Condition

    private Map<String, Object> data;   // flexible FHIR payload
}

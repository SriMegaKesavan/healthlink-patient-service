package com.healthlink.patient_service.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

/** Combined response for GET /api/patients/my-records */
@Data @Builder
public class HealthSummaryResponse {
    private PatientResponse patient;
    private List<AppointmentResponse> appointments;
    private List<Map<String, Object>> observations;   // FHIR — flexible structure
    private List<Map<String, Object>> conditions;     // FHIR — flexible structure
    private int totalRecords;
}

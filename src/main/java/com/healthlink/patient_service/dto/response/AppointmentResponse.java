package com.healthlink.patient_service.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class AppointmentResponse {
    private Long id;
    private String facilityId;
    private String doctorId;
    private LocalDateTime appointmentDate;
    private String status;
    private String type;
    private String notes;
    private LocalDateTime createdAt;
}

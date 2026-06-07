package com.healthlink.patient_service.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder
public class PatientResponse {
    private Long id;
    private String emiratesId;     // NOTE: never log this raw — mask in logs only
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String nationality;
    private String phone;
    private String email;
    private String insuranceProvider;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

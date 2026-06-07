package com.healthlink.patient_service.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreatePatientRequest {

    @NotBlank(message = "Emirates ID is required")
    @Pattern(regexp = "\\d{3}-\\d{4}-\\d{7}-\\d", message = "Invalid Emirates ID format")
    private String emiratesId;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private String gender;
    private String nationality;
    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    private String insuranceId;
    private String insuranceProvider;
}

package com.healthlink.patient_service.mapper;

import com.healthlink.patient_service.dto.request.CreatePatientRequest;
import com.healthlink.patient_service.dto.response.AppointmentResponse;
import com.healthlink.patient_service.dto.response.PatientResponse;
import com.healthlink.patient_service.entity.Appointment;
import com.healthlink.patient_service.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public Patient toEntity(CreatePatientRequest req) {
        return Patient.builder()
                .emiratesId(req.getEmiratesId())
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .dateOfBirth(req.getDateOfBirth())
                .gender(req.getGender())
                .nationality(req.getNationality())
                .phone(req.getPhone())
                .email(req.getEmail())
                .insuranceId(req.getInsuranceId())
                .insuranceProvider(req.getInsuranceProvider())
                .build();
    }

    public PatientResponse toResponse(Patient p) {
        return PatientResponse.builder()
                .id(p.getId())
                .emiratesId(p.getEmiratesId())
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .dateOfBirth(p.getDateOfBirth())
                .gender(p.getGender())
                .nationality(p.getNationality())
                .phone(p.getPhone())
                .email(p.getEmail())
                .insuranceProvider(p.getInsuranceProvider())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    public AppointmentResponse toAppointmentResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .facilityId(a.getFacilityId())
                .doctorId(a.getDoctorId())
                .appointmentDate(a.getAppointmentDate())
                .status(a.getStatus())
                .type(a.getType())
                .notes(a.getNotes())
                .createdAt(a.getCreatedAt())
                .build();
    }
}

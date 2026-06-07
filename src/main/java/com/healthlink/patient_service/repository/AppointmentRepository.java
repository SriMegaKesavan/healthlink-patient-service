package com.healthlink.patient_service.repository;

import com.healthlink.patient_service.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByAppointmentDateDesc(Long patientId);
    List<Appointment> findByFacilityIdAndStatus(String facilityId, String status);
}

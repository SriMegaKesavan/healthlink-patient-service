package com.healthlink.patient_service.repository;

import com.healthlink.patient_service.document.PatientRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface PatientRecordRepository extends MongoRepository<PatientRecord, String> {
    List<PatientRecord> findByEmiratesId(String emiratesId);
    Optional<PatientRecord> findByEmiratesIdAndFacilityId(String emiratesId, String facilityId);
}
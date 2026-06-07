package com.healthlink.patient_service.repository;

import com.healthlink.patient_service.document.Observation;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface ObservationRepository extends MongoRepository<Observation, String> {
    List<Observation> findByPatientEmiratesIdOrderByEffectiveDateTimeDesc(String emiratesId);
}

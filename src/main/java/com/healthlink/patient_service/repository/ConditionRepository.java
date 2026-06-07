package com.healthlink.patient_service.repository;

import com.healthlink.patient_service.document.Condition;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface ConditionRepository extends MongoRepository<Condition, String> {
    List<Condition> findByPatientEmiratesIdOrderByRecordedDateDesc(String emiratesId);
}

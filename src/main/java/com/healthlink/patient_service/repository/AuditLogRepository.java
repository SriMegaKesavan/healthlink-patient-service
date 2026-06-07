package com.healthlink.patient_service.repository;

import com.healthlink.patient_service.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByResourceIdOrderByTimestampDesc(String resourceId);
    List<AuditLog> findByUserIdOrderByTimestampDesc(String userId);
}

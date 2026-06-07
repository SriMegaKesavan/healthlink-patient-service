package com.healthlink.patient_service.aspect;

import com.healthlink.patient_service.entity.AuditLog;
import com.healthlink.patient_service.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * AuditAspect — intercepts every method in the service layer and writes
 * an audit record to the database. This is the HIPAA compliance engine.
 *
 * In your interview: "I used AOP so that audit logging is completely separate
 * from business logic. No developer needs to remember to log — it happens
 * automatically for every patient data access, success or failure."
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    /**
     * Intercepts every method in PatientServiceImpl.
     * Runs AROUND the method — captures both success and failure.
     */
    @Around("execution(* com.healthlink.patient_service.service.impl.*.*(..))")
    public Object auditServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String userId = "anonymous";
        String userRole = "UNKNOWN";
        String facilityId = null;

        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            userId = jwt.getSubject();
            // Mask Emirates ID in logs — HIPAA requirement
            // Never log raw Emirates ID, only masked version
            userRole = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .findFirst()
                    .orElse("UNKNOWN")
                    .replace("ROLE_", "");
            facilityId = jwt.getClaimAsString("facilityId");
        }

        String action = deriveAction(joinPoint.getSignature().getName());
        String ipAddress = getClientIp();
        boolean success = true;
        String failureReason = null;
        Object result = null;

        try {
            result = joinPoint.proceed();
        } catch (Throwable ex) {
            success = false;
            failureReason = ex.getMessage();
            log.warn("AUDIT FAILURE — user={} action={} reason={}", maskUserId(userId), action, failureReason);
            throw ex; // re-throw so the controller still gets the exception
        } finally {
            // This runs whether the method succeeded or threw an exception
            AuditLog auditLog = AuditLog.builder()
                    .userId(userId)
                    .userRole(userRole)
                    .facilityId(facilityId)
                    .action(action)
                    .resourceType(deriveResourceType(joinPoint.getSignature().getName()))
                    .ipAddress(ipAddress)
                    .success(success)
                    .failureReason(failureReason)
                    .build();

            auditLogRepository.save(auditLog);
            log.info("AUDIT — user={} role={} action={} success={}", maskUserId(userId), userRole, action, success);
        }

        return result;
    }

    private String deriveAction(String methodName) {
        if (methodName.startsWith("get") || methodName.startsWith("find")) return "READ_PATIENT";
        if (methodName.startsWith("create") || methodName.startsWith("ingest")) return "WRITE_RECORD";
        if (methodName.startsWith("delete")) return "DELETE";
        if (methodName.startsWith("update")) return "UPDATE_RECORD";
        return methodName.toUpperCase();
    }

    private String deriveResourceType(String methodName) {
        if (methodName.contains("Record") || methodName.contains("Fhir")) return "PatientRecord";
        if (methodName.contains("Appointment")) return "Appointment";
        if (methodName.contains("Observation")) return "Observation";
        if (methodName.contains("Condition")) return "Condition";
        return "Patient";
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String forwarded = request.getHeader("X-Forwarded-For");
                return (forwarded != null) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
            }
        } catch (Exception ignored) {
            // Silently ignore exceptions from RequestContextHolder — IP retrieval is non-critical for audit logging
        }
        return "unknown";
    }

    /** Masks Emirates ID anywhere in the userId string for HIPAA compliance */
    private String maskUserId(String userId) {
        if (userId == null) return "unknown";
        // If it looks like an Emirates ID, mask it: 784-****-*******-*
        return userId.replaceAll("(\\d{3})-(\\d{4})-(\\d{7})-(\\d)", "$1-****-*******-*");
    }
}
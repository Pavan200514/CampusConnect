
package com.campusconnect.service;

import com.campusconnect.entity.AuditLog;
import com.campusconnect.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import com.campusconnect.entity.User;
import java.util.List;
import java.util.Optional;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public AuditLog createAuditLog(AuditLog auditLog) {
        return auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    public Optional<AuditLog> getAuditLogById(Long id) {
        return auditLogRepository.findById(id);
    }

    public void deleteAuditLog(Long id) {
        auditLogRepository.deleteById(id);
    }

    public AuditLog logAction(
            User user,
            String entityType,
            Long entityId,
            String action,
            String oldValue,
            String newValue) {

        AuditLog auditLog = new AuditLog();

        auditLog.setUser(user);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setAction(action);
        auditLog.setOldValue(oldValue);
        auditLog.setNewValue(newValue);

        return auditLogRepository.save(auditLog);
    }
}
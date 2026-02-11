package com.api.StorageManagement.StorageManagement.service;

import com.api.StorageManagement.StorageManagement.entity.AuditLog;
import com.api.StorageManagement.StorageManagement.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void logAction(Long userId, String action, String entityType,
            String entityId, String beforeState, String afterState) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .userId(userId)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .beforeState(beforeState)
                    .afterState(afterState)
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to save audit log for action: {} on entity: {}/{}",
                    action, entityType, entityId, e);
        }
    }
}

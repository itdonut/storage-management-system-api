package com.api.StorageManagement.StorageManagement.audit;

import com.api.StorageManagement.StorageManagement.security.CustomUserDetails;
import com.api.StorageManagement.StorageManagement.service.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(auditable)")
    public Object audit(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        // Capture before state (from method arguments)
        String beforeState = null;
        try {
            Object[] args = joinPoint.getArgs();
            if (args.length > 0) {
                beforeState = objectMapper.writeValueAsString(args[0]);
            }
        } catch (Exception e) {
            log.warn("Could not serialize before state for audit", e);
        }

        // Execute the method
        Object result = joinPoint.proceed();

        // Capture after state (from return value)
        String afterState = null;
        try {
            if (result != null) {
                afterState = objectMapper.writeValueAsString(result);
            }
        } catch (Exception e) {
            log.warn("Could not serialize after state for audit", e);
        }

        // Get current user
        Long userId = getCurrentUserId();

        // Determine entity ID from result or arguments
        String entityId = extractEntityId(result, joinPoint.getArgs());

        // Fire audit asynchronously
        auditService.logAction(
                userId,
                auditable.action(),
                auditable.entityType(),
                entityId,
                beforeState,
                afterState);

        return result;
    }

    private Long getCurrentUserId() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
                return userDetails.getId();
            }
        } catch (Exception e) {
            log.warn("Could not determine current user for audit", e);
        }
        return 0L; // System action
    }

    private String extractEntityId(Object result, Object[] args) {
        // Try to extract ID from result via reflection
        if (result != null) {
            try {
                var method = result.getClass().getMethod("getId");
                Object id = method.invoke(result);
                if (id != null)
                    return id.toString();
            } catch (Exception ignored) {
                // Not all results have getId()
            }
        }

        // Fall back to first argument if it's an ID type
        if (args.length > 0) {
            Object firstArg = args[0];
            if (firstArg instanceof Long || firstArg instanceof String) {
                return firstArg.toString();
            }
        }

        return "unknown";
    }
}

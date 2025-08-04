package com.traveltour.traveltour2.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.traveltour.traveltour2.dto.auditlog.response.AuditLogResponse;
import com.traveltour.traveltour2.entity.AuditLog;
import com.traveltour.traveltour2.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    public void log(String entityType, String entityRef, String action, Long userId, String userName,
                    Object oldValue, Object newValue, String description) {
        try {
            HttpServletRequest request = getCurrentRequest();

            String oldValueJson = oldValue != null ? objectMapper.writeValueAsString(oldValue) : null;
            String newValueJson = newValue != null ? objectMapper.writeValueAsString(newValue) : null;
            String changesJson = buildChanges(oldValue, newValue);

            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityRef(entityRef)
                    .action(action)
                    .userId(userId)
                    .userName(userName)
                    .oldValue(oldValueJson)
                    .newValue(newValueJson)
                    .changes(changesJson)
                    .ipAddress(request != null ? getClientIp(request) : null)
                    .userAgent(request != null ? request.getHeader("User-Agent") : null)
                    .description(description)
                    .build();

            auditLogRepository.save(auditLog);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    @Transactional
    public void log(String entityType, String entityRef, String action, Long userId, String userName, String description) {
        log(entityType, entityRef, action, userId, userName, null, null, description);
    }

    /**
     * Overload for User entity (used in BookingService)
     */
    @Transactional
    public void log(String action, String entityType, String entityRef, com.traveltour.traveltour2.entity.User user) {
        Long userId = user != null ? user.getId() : null;
        String userName = user != null ? user.getUsername() : null;
        log(entityType, entityRef, action, userId, userName, null, null, null);
    }

    public Page<AuditLogResponse> getAllLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable)
                .map(AuditLogResponse::fromEntity);
    }

    public Page<AuditLogResponse> getLogsByEntityType(String entityType, Pageable pageable) {
        return auditLogRepository.findByEntityType(entityType, pageable)
                .map(AuditLogResponse::fromEntity);
    }

    public Page<AuditLogResponse> getLogsByEntity(String entityType, String entityRef, Pageable pageable) {
        return auditLogRepository.findByEntityTypeAndEntityRef(entityType, entityRef, pageable)
                .map(AuditLogResponse::fromEntity);
    }

    public Page<AuditLogResponse> getLogsByUser(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable)
                .map(AuditLogResponse::fromEntity);
    }

    public Page<AuditLogResponse> getLogsByAction(String action, Pageable pageable) {
        return auditLogRepository.findByAction(action, pageable)
                .map(AuditLogResponse::fromEntity);
    }

    public Page<AuditLogResponse> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.findByTimestampBetween(startDate, endDate, pageable)
                .map(AuditLogResponse::fromEntity);
    }

    public List<AuditLogResponse> getRecentLogs() {
        return auditLogRepository.findTop10ByOrderByTimestampDesc()
                .stream()
                .map(AuditLogResponse::fromEntity)
                .collect(Collectors.toList());
    }

    private String buildChanges(Object oldValue, Object newValue) throws JsonProcessingException {
        if (oldValue == null || newValue == null) {
            return null;
        }

        Map<String, Object> changes = new HashMap<>();
        changes.put("modified", true);
        return objectMapper.writeValueAsString(changes);
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

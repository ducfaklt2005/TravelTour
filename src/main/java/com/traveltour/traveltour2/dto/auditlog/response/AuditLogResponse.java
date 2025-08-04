package com.traveltour.traveltour2.dto.auditlog.response;

import com.traveltour.traveltour2.entity.AuditLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponse {

    private Long id;
    private String entityType;
    private String entityRef;
    private String action;
    private Long userId;
    private String userName;
    private LocalDateTime timestamp;
    private String oldValue;
    private String newValue;
    private String changes;
    private String ipAddress;
    private String userAgent;
    private String description;

    public static AuditLogResponse fromEntity(AuditLog auditLog) {
        return AuditLogResponse.builder()
                .id(auditLog.getId())
                .entityType(auditLog.getEntityType())
                .entityRef(auditLog.getEntityRef())
                .action(auditLog.getAction())
                .userId(auditLog.getUserId())
                .userName(auditLog.getUserName())
                .timestamp(auditLog.getTimestamp())
                .oldValue(auditLog.getOldValue())
                .newValue(auditLog.getNewValue())
                .changes(auditLog.getChanges())
                .ipAddress(auditLog.getIpAddress())
                .userAgent(auditLog.getUserAgent())
                .description(auditLog.getDescription())
                .build();
    }
}

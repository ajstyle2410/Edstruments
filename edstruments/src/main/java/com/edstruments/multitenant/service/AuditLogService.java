package com.edstruments.multitenant.service;

import com.edstruments.multitenant.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface for audit log management
 */
public interface AuditLogService {
    
    void logAction(Long userId, String action, String resourceType, Long resourceId, String details, String ipAddress);
    
    Page<AuditLog> getAllAuditLogs(Pageable pageable);
    
    Page<AuditLog> getAuditLogsByUser(Long userId, Pageable pageable);
    
    Page<AuditLog> getAuditLogsByAction(String action, Pageable pageable);
    
    Page<AuditLog> getAuditLogsByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable);
}

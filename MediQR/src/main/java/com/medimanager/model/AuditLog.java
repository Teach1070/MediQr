package com.medimanager.model;

import java.time.LocalDateTime;

/**
 * Represents a single entry in the audit log.
 * <p>
 * The audit log tracks all significant actions performed in the system
 * for security, traceability and legal compliance purposes.
 *
 * @author Adem
 * @version 1.0
 */
public class AuditLog {

    private Long id;
    private LocalDateTime timestamp;
    private String userId;
    private String userType;
    private String action;
    private String entityType;
    private String entityId;
    private String details;
    private String ipAddress;

    /**
     * Default constructor.
     */
    public AuditLog() {
    }

    /**
     * Constructs an AuditLog with all required fields.
     *
     * @param userId     the identifier of the user who performed the action
     * @param userType   the type of user (e.g. DOCTOR, PHARMACIST, SYSTEM)
     * @param action     the action performed (e.g. PATIENT_CREATED, LOGIN)
     * @param entityType the type of entity affected (e.g. PATIENT, PRESCRIPTION)
     * @param entityId   the identifier of the affected entity
     * @param details    additional details about the action
     */
    public AuditLog(String userId, String userType, String action,
                    String entityType, String entityId, String details) {
        this.userId = userId;
        this.userType = userType;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.details = details;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    @Override
    public String toString() {
        return "AuditLog{" +
                "id=" + id +
                ", timestamp=" + timestamp +
                ", userId='" + userId + '\'' +
                ", action='" + action + '\'' +
                ", entityType='" + entityType + '\'' +
                ", entityId='" + entityId + '\'' +
                '}';
    }
}

package com.company.procurepulse.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_name", nullable = false, length = 60)
    private String entityName;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "action", nullable = false, length = 60)
    private String action;

    @Column(name = "actor", nullable = false, length = 120)
    private String actor;

    @Column(name = "at_time", nullable = false)
    private LocalDateTime atTime;

    @Column(name = "remarks", length = 255)
    private String remarks;

    // ===== Constructors =====

    public AuditLog() {
        // Required by Hibernate
    }

    public AuditLog(String entityName, Long entityId,
                    String action, String actor, String remarks) {
        this.entityName = entityName;
        this.entityId = entityId;
        this.action = action;
        this.actor = actor;
        this.remarks = remarks;
        this.atTime = LocalDateTime.now();
    }

    // ===== Getters ONLY (Immutable Design) =====

    public Long getId() {
        return id;
    }

    public String getEntityName() {
        return entityName;
    }

    public Long getEntityId() {
        return entityId;
    }

    public String getAction() {
        return action;
    }

    public String getActor() {
        return actor;
    }

    public LocalDateTime getAtTime() {
        return atTime;
    }

    public String getRemarks() {
        return remarks;
    }

    @Override
    public String toString() {
        return "AuditLog [id=" + id +
                ", entityName=" + entityName +
                ", entityId=" + entityId +
                ", action=" + action +
                ", actor=" + actor +
                ", atTime=" + atTime + "]";
    }
}
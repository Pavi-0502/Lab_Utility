package com.lab.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lab_systems")
public class LabSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String systemNumber;

    @Column(nullable = false)
    private String ipAddress;

    @Column(nullable = false)
    private String labName;

    @Column(nullable = false)
    private String location;

    @Enumerated(EnumType.STRING)
    private SystemStatus status = SystemStatus.INACTIVE;

    private LocalDateTime registeredAt = LocalDateTime.now();

    public enum SystemStatus {
        ACTIVE, INACTIVE, IN_USE
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSystemNumber() { return systemNumber; }
    public void setSystemNumber(String systemNumber) { this.systemNumber = systemNumber; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getLabName() { return labName; }
    public void setLabName(String labName) { this.labName = labName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public SystemStatus getStatus() { return status; }
    public void setStatus(SystemStatus status) { this.status = status; }

    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
}

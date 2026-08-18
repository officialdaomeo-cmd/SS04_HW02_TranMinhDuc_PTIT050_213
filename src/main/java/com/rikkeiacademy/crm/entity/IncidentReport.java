package com.rikkeiacademy.crm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "incident_reports")
public class IncidentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String vehiclePlate;

    @Column(nullable = false)
    private String incidentType;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String incidentTime;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private Integer severity;

    // JPA/Hibernate requires a no-argument constructor
    protected IncidentReport() {
    }

    public IncidentReport(String vehiclePlate, String incidentType, String location, String incidentTime, String description, Integer severity) {
        this.vehiclePlate = vehiclePlate;
        this.incidentType = incidentType;
        this.location = location;
        this.incidentTime = incidentTime;
        this.description = description;
        this.severity = severity;
    }

    public Long getId() {
        return id;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public String getLocation() {
        return location;
    }

    public String getIncidentTime() {
        return incidentTime;
    }

    public String getDescription() {
        return description;
    }

    public Integer getSeverity() {
        return severity;
    }
}

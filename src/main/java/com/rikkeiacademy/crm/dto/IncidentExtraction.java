package com.rikkeiacademy.crm.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record IncidentExtraction(
    @NotBlank(message = "Vehicle plate must not be blank")
    String vehiclePlate,
    
    @NotBlank(message = "Incident type must not be blank")
    String incidentType,
    
    @NotBlank(message = "Location must not be blank")
    String location,
    
    @NotBlank(message = "Incident time must not be blank")
    String incidentTime,
    
    @NotBlank(message = "Description must not be blank")
    String description,
    
    @NotNull(message = "Severity must not be null")
    @Min(value = 1, message = "Severity must be at least 1")
    @Max(value = 5, message = "Severity must be at most 5")
    Integer severity
) {}

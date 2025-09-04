package com.trainrouting.dto;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public class RouteSearchRequest {
    private String sourceStationCode;
    private String destinationStationCode;
    private int maxConnections = 2; // Default to 2 connections
    private BigDecimal maxCost;
    private String preferredClass = "SLEEPER"; // SLEEPER, AC3, AC2, AC1
    
    // Constructors
    public RouteSearchRequest() {}
    
    public RouteSearchRequest(String sourceStationCode, String destinationStationCode, 
                            int maxConnections, BigDecimal maxCost, String preferredClass) {
        this.sourceStationCode = sourceStationCode;
        this.destinationStationCode = destinationStationCode;
        this.maxConnections = maxConnections;
        this.maxCost = maxCost;
        this.preferredClass = preferredClass;
    }
    
    // Getters and Setters
    public String getSourceStationCode() {
        return sourceStationCode;
    }
    
    public void setSourceStationCode(String sourceStationCode) {
        this.sourceStationCode = sourceStationCode;
    }
    
    public String getDestinationStationCode() {
        return destinationStationCode;
    }
    
    public void setDestinationStationCode(String destinationStationCode) {
        this.destinationStationCode = destinationStationCode;
    }
    
    public int getMaxConnections() {
        return maxConnections;
    }
    
    public void setMaxConnections(int maxConnections) {
        this.maxConnections = maxConnections;
    }
    
    public BigDecimal getMaxCost() {
        return maxCost;
    }
    
    public void setMaxCost(BigDecimal maxCost) {
        this.maxCost = maxCost;
    }
    
    public String getPreferredClass() {
        return preferredClass;
    }
    
    public void setPreferredClass(String preferredClass) {
        this.preferredClass = preferredClass;
    }
}

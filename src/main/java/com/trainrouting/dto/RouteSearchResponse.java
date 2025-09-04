package com.trainrouting.dto;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public class RouteSearchResponse {
    private List<Journey> journeys;
    private String searchSummary;
    private int totalRoutesFound;
    
    // Constructors
    public RouteSearchResponse() {}
    
    public RouteSearchResponse(List<Journey> journeys, String searchSummary, int totalRoutesFound) {
        this.journeys = journeys;
        this.searchSummary = searchSummary;
        this.totalRoutesFound = totalRoutesFound;
    }
    
    // Getters and Setters
    public List<Journey> getJourneys() {
        return journeys;
    }
    
    public void setJourneys(List<Journey> journeys) {
        this.journeys = journeys;
    }
    
    public String getSearchSummary() {
        return searchSummary;
    }
    
    public void setSearchSummary(String searchSummary) {
        this.searchSummary = searchSummary;
    }
    
    public int getTotalRoutesFound() {
        return totalRoutesFound;
    }
    
    public void setTotalRoutesFound(int totalRoutesFound) {
        this.totalRoutesFound = totalRoutesFound;
    }
    
    // Inner classes for journey structure
    public static class Journey {
        private List<TrainSegment> segments;
        private BigDecimal totalCost;
        private LocalTime totalTravelTime;
        private int numberOfConnections;
        private String journeyType; // DIRECT, ONE_CONNECTION, MULTI_CONNECTION
        
        // Constructors
        public Journey() {}
        
        public Journey(List<TrainSegment> segments, BigDecimal totalCost, 
                      LocalTime totalTravelTime, int numberOfConnections, String journeyType) {
            this.segments = segments;
            this.totalCost = totalCost;
            this.totalTravelTime = totalTravelTime;
            this.numberOfConnections = numberOfConnections;
            this.journeyType = journeyType;
        }
        
        // Getters and Setters
        public List<TrainSegment> getSegments() {
            return segments;
        }
        
        public void setSegments(List<TrainSegment> segments) {
            this.segments = segments;
        }
        
        public BigDecimal getTotalCost() {
            return totalCost;
        }
        
        public void setTotalCost(BigDecimal totalCost) {
            this.totalCost = totalCost;
        }
        
        public LocalTime getTotalTravelTime() {
            return totalTravelTime;
        }
        
        public void setTotalTravelTime(LocalTime totalTravelTime) {
            this.totalTravelTime = totalTravelTime;
        }
        
        public int getNumberOfConnections() {
            return numberOfConnections;
        }
        
        public void setNumberOfConnections(int numberOfConnections) {
            this.numberOfConnections = numberOfConnections;
        }
        
        public String getJourneyType() {
            return journeyType;
        }
        
        public void setJourneyType(String journeyType) {
            this.journeyType = journeyType;
        }
    }
    
    public static class TrainSegment {
        private String trainNumber;
        private String trainName;
        private String sourceStationCode;
        private String sourceStationName;
        private String destinationStationCode;
        private String destinationStationName;
        private LocalTime departureTime;
        private LocalTime arrivalTime;
        private BigDecimal fare;
        private String travelClass;
        private LocalTime duration;
        
        // Constructors
        public TrainSegment() {}
        
        public TrainSegment(String trainNumber, String trainName, String sourceStationCode, 
                           String sourceStationName, String destinationStationCode, 
                           String destinationStationName, LocalTime departureTime, 
                           LocalTime arrivalTime, BigDecimal fare, String travelClass, LocalTime duration) {
            this.trainNumber = trainNumber;
            this.trainName = trainName;
            this.sourceStationCode = sourceStationCode;
            this.sourceStationName = sourceStationName;
            this.destinationStationCode = destinationStationCode;
            this.destinationStationName = destinationStationName;
            this.departureTime = departureTime;
            this.arrivalTime = arrivalTime;
            this.fare = fare;
            this.travelClass = travelClass;
            this.duration = duration;
        }
        
        // Getters and Setters
        public String getTrainNumber() {
            return trainNumber;
        }
        
        public void setTrainNumber(String trainNumber) {
            this.trainNumber = trainNumber;
        }
        
        public String getTrainName() {
            return trainName;
        }
        
        public void setTrainName(String trainName) {
            this.trainName = trainName;
        }
        
        public String getSourceStationCode() {
            return sourceStationCode;
        }
        
        public void setSourceStationCode(String sourceStationCode) {
            this.sourceStationCode = sourceStationCode;
        }
        
        public String getSourceStationName() {
            return sourceStationName;
        }
        
        public void setSourceStationName(String sourceStationName) {
            this.sourceStationName = sourceStationName;
        }
        
        public String getDestinationStationCode() {
            return destinationStationCode;
        }
        
        public void setDestinationStationCode(String destinationStationCode) {
            this.destinationStationCode = destinationStationCode;
        }
        
        public String getDestinationStationName() {
            return destinationStationName;
        }
        
        public void setDestinationStationName(String destinationStationName) {
            this.destinationStationName = destinationStationName;
        }
        
        public LocalTime getDepartureTime() {
            return departureTime;
        }
        
        public void setDepartureTime(LocalTime departureTime) {
            this.departureTime = departureTime;
        }
        
        public LocalTime getArrivalTime() {
            return arrivalTime;
        }
        
        public void setArrivalTime(LocalTime arrivalTime) {
            this.arrivalTime = arrivalTime;
        }
        
        public BigDecimal getFare() {
            return fare;
        }
        
        public void setFare(BigDecimal fare) {
            this.fare = fare;
        }
        
        public String getTravelClass() {
            return travelClass;
        }
        
        public void setTravelClass(String travelClass) {
            this.travelClass = travelClass;
        }
        
        public LocalTime getDuration() {
            return duration;
        }
        
        public void setDuration(LocalTime duration) {
            this.duration = duration;
        }
    }
}

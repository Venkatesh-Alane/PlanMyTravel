package com.trainrouting.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "train_routes")
public class TrainRoute {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;
    
    @NotNull
    @Column(name = "sequence_number", nullable = false)
    private Integer sequenceNumber;
    
    @Column(name = "arrival_time")
    private LocalTime arrivalTime;
    
    @Column(name = "departure_time")
    private LocalTime departureTime;
    
    @Column(name = "halt_duration_minutes")
    private Integer haltDurationMinutes;
    
    @Column(name = "distance_from_source", precision = 10, scale = 2)
    private BigDecimal distanceFromSource;
    
    @Column(name = "fare_sleeper", precision = 10, scale = 2)
    private BigDecimal fareSleeper;
    
    @Column(name = "fare_ac3", precision = 10, scale = 2)
    private BigDecimal fareAc3;
    
    @Column(name = "fare_ac2", precision = 10, scale = 2)
    private BigDecimal fareAc2;
    
    @Column(name = "fare_ac1", precision = 10, scale = 2)
    private BigDecimal fareAc1;
    
    @Column(name = "day_number")
    private Integer dayNumber = 1;

    // Constructors
    public TrainRoute() {}

    public TrainRoute(Train train, Station station, Integer sequenceNumber, LocalTime arrivalTime, 
                     LocalTime departureTime, Integer haltDurationMinutes, BigDecimal distanceFromSource) {
        this.train = train;
        this.station = station;
        this.sequenceNumber = sequenceNumber;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.haltDurationMinutes = haltDurationMinutes;
        this.distanceFromSource = distanceFromSource;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Train getTrain() {
        return train;
    }

    public void setTrain(Train train) {
        this.train = train;
    }

    public Station getStation() {
        return station;
    }

    public void setStation(Station station) {
        this.station = station;
    }

    public Integer getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(Integer sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public Integer getHaltDurationMinutes() {
        return haltDurationMinutes;
    }

    public void setHaltDurationMinutes(Integer haltDurationMinutes) {
        this.haltDurationMinutes = haltDurationMinutes;
    }

    public BigDecimal getDistanceFromSource() {
        return distanceFromSource;
    }

    public void setDistanceFromSource(BigDecimal distanceFromSource) {
        this.distanceFromSource = distanceFromSource;
    }

    public BigDecimal getFareSleeper() {
        return fareSleeper;
    }

    public void setFareSleeper(BigDecimal fareSleeper) {
        this.fareSleeper = fareSleeper;
    }

    public BigDecimal getFareAc3() {
        return fareAc3;
    }

    public void setFareAc3(BigDecimal fareAc3) {
        this.fareAc3 = fareAc3;
    }

    public BigDecimal getFareAc2() {
        return fareAc2;
    }

    public void setFareAc2(BigDecimal fareAc2) {
        this.fareAc2 = fareAc2;
    }

    public BigDecimal getFareAc1() {
        return fareAc1;
    }

    public void setFareAc1(BigDecimal fareAc1) {
        this.fareAc1 = fareAc1;
    }

    public Integer getDayNumber() {
        return dayNumber;
    }

    public void setDayNumber(Integer dayNumber) {
        this.dayNumber = dayNumber;
    }

    @Override
    public String toString() {
        return "TrainRoute{" +
                "id=" + id +
                ", sequenceNumber=" + sequenceNumber +
                ", arrivalTime=" + arrivalTime +
                ", departureTime=" + departureTime +
                ", distanceFromSource=" + distanceFromSource +
                ", dayNumber=" + dayNumber +
                '}';
    }
}

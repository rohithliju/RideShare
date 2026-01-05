package com.app.rideShare.modal;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rides")
@EntityListeners(AuditingEntityListener.class)
public class Ride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String source;

    @Column(nullable = false, length = 50)
    private String destination;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    @Column(nullable = false)
    private double distance;

    @Column(nullable = false)
    private BigDecimal farePerSeat;

    @Column(nullable = false)
    private int availableSeats;

    @Column(nullable = false, length = 20)
    private String rideStatus = "NOT_STARTED"; 

    @Column(nullable = false, length = 20)
    private String registrationStatus = "ACTIVE"; 

    @Column(nullable = false)
    private boolean cancellationRequested = false;

    @Column(nullable = false, length = 20)
    private String updateRequestStatus; 

    @Column(length = 50)
    private String pendingSource;
    @Column(length = 50)
    private String pendingDestination;
    @Column
    private LocalDateTime pendingDepartureTime;
    @Column
    private Double pendingDistance;
    @Column
    private BigDecimal pendingFarePerSeat;
    @Column
    private Integer pendingAvailableSeats;

    @ManyToOne
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdOn;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime modifiedOn;

    

    public Ride() {
        this.updateRequestStatus = "NONE";
    }

    public Ride(String source, String destination, LocalDateTime departureTime, double distance, BigDecimal farePerSeat, int availableSeats, String rideStatus, String registrationStatus, Driver driver) {
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.distance = distance;
        this.farePerSeat = farePerSeat;
        this.availableSeats = availableSeats;
        this.rideStatus = rideStatus;
        this.registrationStatus = registrationStatus;
        this.driver = driver;
        this.updateRequestStatus = "NONE";
    }

    

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public BigDecimal getFarePerSeat() {
        return farePerSeat;
    }

    public void setFarePerSeat(BigDecimal farePerSeat) {
        this.farePerSeat = farePerSeat;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public String getRideStatus() {
        return rideStatus;
    }

    public void setRideStatus(String rideStatus) {
        this.rideStatus = rideStatus;
    }

    public String getRegistrationStatus() {
        return registrationStatus;
    }

    public void setRegistrationStatus(String registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public boolean isCancellationRequested() {
        return cancellationRequested;
    }

    public void setCancellationRequested(boolean cancellationRequested) {
        this.cancellationRequested = cancellationRequested;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
    }

    public LocalDateTime getModifiedOn() {
        return modifiedOn;
    }

    public void setModifiedOn(LocalDateTime modifiedOn) {
        this.modifiedOn = modifiedOn;
    }

    public String getUpdateRequestStatus() {
        return updateRequestStatus;
    }

    public void setUpdateRequestStatus(String updateRequestStatus) {
        this.updateRequestStatus = updateRequestStatus;
    }

    public String getPendingSource() {
        return pendingSource;
    }

    public void setPendingSource(String pendingSource) {
        this.pendingSource = pendingSource;
    }

    public String getPendingDestination() {
        return pendingDestination;
    }

    public void setPendingDestination(String pendingDestination) {
        this.pendingDestination = pendingDestination;
    }

    public LocalDateTime getPendingDepartureTime() {
        return pendingDepartureTime;
    }

    public void setPendingDepartureTime(LocalDateTime pendingDepartureTime) {
        this.pendingDepartureTime = pendingDepartureTime;
    }

    public Double getPendingDistance() {
        return pendingDistance;
    }

    public void setPendingDistance(Double pendingDistance) {
        this.pendingDistance = pendingDistance;
    }

    public BigDecimal getPendingFarePerSeat() {
        return pendingFarePerSeat;
    }

    public void setPendingFarePerSeat(BigDecimal pendingFarePerSeat) {
        this.pendingFarePerSeat = pendingFarePerSeat;
    }

    public Integer getPendingAvailableSeats() {
        return pendingAvailableSeats;
    }

    public void setPendingAvailableSeats(Integer pendingAvailableSeats) {
        this.pendingAvailableSeats = pendingAvailableSeats;
    }
}

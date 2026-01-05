package com.app.rideShare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RideResponseDTO {
    private Long id;
    private Long rideId; 
    private String source;
    private String destination;
    private LocalDateTime departureTime;
    private double distance;
    private BigDecimal farePerSeat;
    private String status;
    private String rideStatus; 
    private DriverResponseDTO driver;
    
    
    private String driverName;
    private Integer driverId;
    private String vehicleMake;
    private String vehicleModel;
    private int availableSeats;
    private double driverRating;
    private LocalDateTime createdOn;

    
    public RideResponseDTO() {}

    public RideResponseDTO(Long id, String source, String destination, LocalDateTime departureTime, double distance, BigDecimal farePerSeat, String status, DriverResponseDTO driver) {
        this.id = id;
        this.rideId = id; 
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.distance = distance;
        this.farePerSeat = farePerSeat;
        this.status = status;
        this.rideStatus = status; 
        this.driver = driver;
        
        
        if (driver != null) {
            this.driverName = driver.getDriverName();
            this.driverId = driver.getDriverId();
            this.vehicleMake = driver.getVehicleMake();
            this.vehicleModel = driver.getVehicleModel();
        }
        
     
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRideStatus() {
        return rideStatus;
    }

    public void setRideStatus(String rideStatus) {
        this.rideStatus = rideStatus;
    }

    public DriverResponseDTO getDriver() {
        return driver;
    }

    public void setDriver(DriverResponseDTO driver) {
        this.driver = driver;
    }

    public Long getRideId() {
        return rideId;
    }

    public void setRideId(Long rideId) {
        this.rideId = rideId;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public String getVehicleMake() {
        return vehicleMake;
    }

    public void setVehicleMake(String vehicleMake) {
        this.vehicleMake = vehicleMake;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public double getDriverRating() {
        return driverRating;
    }

    public void setDriverRating(double driverRating) {
        this.driverRating = driverRating;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
    }
}

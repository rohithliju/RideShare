package com.app.rideShare.dto;

public class DriverResponseDTO {
    private Integer driverId;
    private String driverName;
    private String vehicleMake;
    private String vehicleModel;

  
    public DriverResponseDTO() {}

    public DriverResponseDTO(Integer driverId, String driverName, String vehicleMake, String vehicleModel) {
        this.driverId = driverId;
        this.driverName = driverName;
        this.vehicleMake = vehicleMake;
        this.vehicleModel = vehicleModel;
    }

    
    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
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

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }
}

package com.app.rideShare.dto;

import jakarta.validation.constraints.*;

public class DriverRegistrationRequest {

    @NotBlank(message = "Driver name is required")
    @Size(min = 2, max = 50, message = "Driver name must be between 2 and 50 characters")
    private String driverName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    @NotNull(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be 10 digits")
    private Long mobile;

    @NotBlank(message = "License number is required")
    @Pattern(regexp = "^LI\\d{7}$", message = "License number must start with 'LI' followed by 7 digits")
    private String licenseNumber;

    @NotBlank(message = "Vehicle make is required")
    @Size(min = 2, max = 30, message = "Vehicle make must be between 2 and 30 characters")
    private String vehicleMake;

    @NotBlank(message = "Vehicle model is required")
    @Size(min = 2, max = 30, message = "Vehicle model must be between 2 and 30 characters")
    private String vehicleModel;

    @NotNull(message = "Available seats is required")
    @Min(value = 1, message = "Available seats must be at least 1")
    @Max(value = 10, message = "Available seats cannot exceed 10")
    private Integer availableSeats;

    

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getMobile() {
        return mobile;
    }

    public void setMobile(Long mobile) {
        this.mobile = mobile;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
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

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }
}

package com.app.rideShare.controller;

import com.app.rideShare.dto.DriverDTO;
import com.app.rideShare.modal.Driver;
import com.app.rideShare.modal.Passenger;
import com.app.rideShare.service.DriverService;
import com.app.rideShare.service.PassengerService;
import com.app.rideShare.service.RideService;
import com.app.rideShare.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins="http://localhost:4200")
public class AdminController {

    @Autowired
    private RideService rideService;

    @Autowired
    private DriverService driverService;

    @Autowired
    private PassengerService passengerService;

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/rides/pending")
    public ResponseEntity<List<com.app.rideShare.dto.RideResponseDTO>> getPendingRides() {
        try {
            List<com.app.rideShare.dto.RideResponseDTO> pendingRides = rideService.getPendingRides();
            return ResponseEntity.ok(pendingRides);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/rides/pending-updates")
    public ResponseEntity<List<com.app.rideShare.dto.RideResponseDTO>> getPendingUpdateRequests() {
        try {
            List<com.app.rideShare.dto.RideResponseDTO> pendingUpdates = rideService.getPendingUpdateRequests();
            return ResponseEntity.ok(pendingUpdates);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/rides/pending-cancellations")
    public ResponseEntity<List<com.app.rideShare.dto.RideResponseDTO>> getPendingCancellationRequests() {
        try {
            List<com.app.rideShare.dto.RideResponseDTO> pendingCancellations = rideService.getPendingCancellationRequests();
            return ResponseEntity.ok(pendingCancellations);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/rides/cancelled")
    public ResponseEntity<List<com.app.rideShare.dto.RideResponseDTO>> getCancelledRides() {
        try {
            List<com.app.rideShare.dto.RideResponseDTO> cancelledRides = rideService.getCancelledRides();
            return ResponseEntity.ok(cancelledRides);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PutMapping("/rides/{rideId}/status")
    public ResponseEntity<?> updateRideRegistrationStatus(@PathVariable Long rideId, @RequestParam String status) {
        try {
            rideService.updateRideRegistrationStatus(rideId, status);
            return ResponseEntity.ok("Ride registration status updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/drivers")
    public ResponseEntity<List<Driver>> getAllDrivers(@RequestParam(required = false) String sortBy) {
        List<Driver> drivers;
        if (sortBy != null) {
            switch (sortBy) {
                case "avgRating":
                    drivers = driverService.getAllDriversSortedByAvgRating();
                    break;
                case "registrationTime":
                    drivers = driverService.getAllDriversSortedByRegistrationTime();
                    break;
                default:
                    drivers = driverService.getAllDrivers();
                    break;
            }
        } else {
            drivers = driverService.getAllDrivers();
        }
        return ResponseEntity.ok(drivers);
    }

    @GetMapping("/passengers")
    public ResponseEntity<List<Passenger>> getAllPassengers(@RequestParam(required = false) String sortBy) {
        List<Passenger> passengers;
        if (sortBy != null && sortBy.equals("totalRides")) {
            passengers = passengerService.getAllPassengersSortedByTotalRides();
        } else {
            passengers = passengerService.getAllPassengers();
        }
        return ResponseEntity.ok(passengers);
    }

    @PutMapping("/drivers/{driverId}/terminate")
    public ResponseEntity<?> terminateDriver(@PathVariable Integer driverId) {
        try {
            driverService.terminateDriver(driverId);
            return ResponseEntity.ok("Driver terminated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/rides/{rideId}/approve-update")
    public ResponseEntity<?> approveRideUpdate(@PathVariable Long rideId) {
        try {
            rideService.approveRideUpdate(rideId);
            return ResponseEntity.ok("Ride update approved successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/rides/{rideId}/reject-update")
    public ResponseEntity<?> rejectRideUpdate(@PathVariable Long rideId) {
        try {
            rideService.rejectRideUpdate(rideId);
            return ResponseEntity.ok("Ride update rejected successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/rides/{rideId}/approve-cancellation")
    public ResponseEntity<?> approveCancellation(@PathVariable Long rideId) {
        try {
            rideService.approveCancellation(rideId);
            return ResponseEntity.ok("Cancellation approved successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/rides/{rideId}/reject-cancellation")
    public ResponseEntity<?> rejectCancellation(@PathVariable Long rideId) {
        try {
            rideService.rejectCancellation(rideId);
            return ResponseEntity.ok("Ride cancellation rejected successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<com.app.rideShare.modal.AuditLog>> getAllAuditLogs() {
        return ResponseEntity.ok(auditLogService.getAllAuditLogs());
    }

    @PostMapping("/drivers")
    public ResponseEntity<?> createDriverByAdmin(@RequestBody DriverDTO driverDTO) {
        try {
            driverService.createDriverByAdmin(driverDTO);
            return ResponseEntity.ok("Driver created successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

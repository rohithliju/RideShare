package com.app.rideShare.controller;

import com.app.rideShare.dto.DriverDTO;
import com.app.rideShare.dto.RideCreationRequest;
import com.app.rideShare.dto.RideUpdateRequest;
import com.app.rideShare.dto.RideResponseDTO;
import com.app.rideShare.dto.PasswordChangeRequest;
import com.app.rideShare.modal.Driver;
import com.app.rideShare.modal.User;
import com.app.rideShare.service.DriverService;
import com.app.rideShare.service.RideService;
import com.app.rideShare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/driver")
@CrossOrigin(origins="http://localhost:4200")
public class DriverController {

    @Autowired
    private RideService rideService;

    @Autowired
    private DriverService driverService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/rides")
    public ResponseEntity<?> createRide(@RequestBody RideCreationRequest request, @RequestParam String userEmail) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("Driver user not found. Please ensure you are logged in as a driver.");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("Only drivers can create rides.");
            }
            rideService.createRide(request, driverUser);
            return ResponseEntity.ok("Ride created successfully. Waiting for admin approval.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/rides/{rideId}/status")
    public ResponseEntity<?> updateRideStatus(@PathVariable Long rideId, @RequestParam String status, @RequestParam String userEmail) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("Driver user not found. Please ensure you are logged in as a driver.");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("Only drivers can update ride status.");
            }
            rideService.updateRideStatus(rideId, status, driverUser);
            return ResponseEntity.ok("Ride status updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/rides/{rideId}")
    public ResponseEntity<?> updateRideDetails(@PathVariable Long rideId, @RequestBody RideUpdateRequest request, @RequestParam String userEmail) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("Driver user not found. Please ensure you are logged in as a driver.");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("Only drivers can update ride details.");
            }
            
            rideService.updateRideDetails(rideId, request, driverUser);
            
            return ResponseEntity.ok("Ride details updated successfully. Waiting for admin approval.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/rides/{rideId}/request-cancellation")
    public ResponseEntity<?> requestRideCancellation(@PathVariable Long rideId, @RequestParam String userEmail) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("Driver user not found. Please ensure you are logged in as a driver.");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("Only drivers can request ride cancellation.");
            }
            rideService.requestRideCancellation(rideId, driverUser);
            return ResponseEntity.ok("Ride cancellation requested. Waiting for admin approval.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/rides/active")
    public ResponseEntity<List<RideResponseDTO>> getAllActiveRides(@RequestParam(required = false) String sortBy) {
        List<RideResponseDTO> rides;
        if (sortBy != null) {
            switch (sortBy) {
                case "fare":
                    rides = rideService.getAllActiveRidesSortedByFare();
                    break;
                case "distance":
                    rides = rideService.getAllActiveRidesSortedByDistance();
                    break;
                default:
                    rides = rideService.getAllActiveRides();
                    break;
            }
        } else {
            rides = rideService.getAllActiveRides();
        }
        return ResponseEntity.ok(rides);
    }

    @GetMapping("/rides/my-rides")
    public ResponseEntity<?> getMyRides(@RequestParam String userEmail, @RequestParam(required = false) String sortBy) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("Driver user not found");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("User is not a driver");
            }
            if (driverUser.getDriver() == null) {
                return ResponseEntity.badRequest().body("Driver profile not found");
            }
            
            List<RideResponseDTO> rides;
            if (sortBy != null) {
                switch (sortBy) {
                    case "fare":
                        rides = rideService.getRidesByDriverSortedByFare(driverUser.getDriver());
                        break;
                    case "distance":
                        rides = rideService.getRidesByDriverSortedByDistance(driverUser.getDriver());
                        break;
                    default:
                        rides = rideService.getRidesByDriver(driverUser.getDriver());
                        break;
                }
            } else {
                rides = rideService.getRidesByDriver(driverUser.getDriver());
            }
            return ResponseEntity.ok(rides);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/rides/all-my-rides")
    public ResponseEntity<?> getAllMyRides(@RequestParam String userEmail) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("Driver user not found");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("User is not a driver");
            }
            if (driverUser.getDriver() == null) {
                return ResponseEntity.badRequest().body("Driver profile not found");
            }
            List<RideResponseDTO> rides = rideService.getAllRidesByDriver(driverUser.getDriver());
            return ResponseEntity.ok(rides);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }



    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestParam String userEmail, @RequestBody DriverDTO request) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("User not found");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("User is not a driver");
            }
            
            Driver updatedDriver = driverService.updateDriverProfile(driverUser.getDriver().getDriverId(), request);
            return ResponseEntity.ok(updatedDriver);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestParam String userEmail, @RequestBody PasswordChangeRequest request) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("User not found");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("User is not a driver");
            }
            
            driverService.changePassword(driverUser.getDriver().getDriverId(), request);
            return ResponseEntity.ok("Password changed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/total-ratings")
    public ResponseEntity<?> getTotalRatings(@RequestParam String userEmail) {
        try {
            User driverUser = userRepository.findByEmail(userEmail);
            if (driverUser == null) {
                return ResponseEntity.badRequest().body("Driver user not found");
            }
            if (!"DRIVER".equals(driverUser.getRole())) {
                return ResponseEntity.badRequest().body("User is not a driver");
            }
            if (driverUser.getDriver() == null) {
                return ResponseEntity.badRequest().body("Driver profile not found");
            }
            long totalRatings = driverService.getTotalRatingsForDriver(driverUser.getDriver());
            return ResponseEntity.ok(totalRatings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}

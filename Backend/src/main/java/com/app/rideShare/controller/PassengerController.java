package com.app.rideShare.controller;

import com.app.rideShare.dto.PassengerProfileUpdateRequest;
import com.app.rideShare.dto.RatingRequest;
import com.app.rideShare.dto.RideResponseDTO;
import com.app.rideShare.dto.BookingResponseDTO;
import com.app.rideShare.modal.User;
import com.app.rideShare.service.BookingService;
import com.app.rideShare.service.PassengerService;
import com.app.rideShare.service.RatingService;
import com.app.rideShare.service.RideService;
import com.app.rideShare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/passenger")
@CrossOrigin(origins="http://localhost:4200")
public class PassengerController {

    @Autowired
    private PassengerService passengerService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private RideService rideService;

    @Autowired
    private UserRepository userRepository;

    @PutMapping("/deactivate")
    public ResponseEntity<?> deactivateAccount(@RequestParam String userEmail) {
        try {
            User passengerUser = userRepository.findByEmail(userEmail);
            if (passengerUser == null) {
                return ResponseEntity.badRequest().body("Passenger user not found. Please ensure you are logged in as a passenger.");
            }
            if (!"PASSENGER".equals(passengerUser.getRole())) {
                return ResponseEntity.badRequest().body("Only passengers can deactivate their account.");
            }
            passengerService.deactivatePassenger(passengerUser);
            return ResponseEntity.ok("Account deactivated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/rides/{rideId}/book")
    public ResponseEntity<?> bookRide(@PathVariable Long rideId, @RequestParam String userEmail) {
        try {
            User passengerUser = userRepository.findByEmail(userEmail);
            if (passengerUser == null) {
                return ResponseEntity.badRequest().body("Passenger user not found. Please ensure you are logged in as a passenger.");
            }
            if (!"PASSENGER".equals(passengerUser.getRole())) {
                return ResponseEntity.badRequest().body("Only passengers can book rides.");
            }
            bookingService.createBooking(rideId, passengerUser);
            return ResponseEntity.ok("Ride booked successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/rides/{rideId}/rate")
    public ResponseEntity<?> rateDriver(@PathVariable Long rideId, @RequestBody RatingRequest request, @RequestParam String userEmail) {
        try {
            User passengerUser = userRepository.findByEmail(userEmail);
            if (passengerUser == null) {
                return ResponseEntity.badRequest().body("Passenger user not found. Please ensure you are logged in as a passenger.");
            }
            if (!"PASSENGER".equals(passengerUser.getRole())) {
                return ResponseEntity.badRequest().body("Only passengers can rate drivers.");
            }
            ratingService.createRating(rideId, request.getRatingValue(), passengerUser);
            return ResponseEntity.ok("Driver rated successfully");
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

    @GetMapping("/bookings")
    public ResponseEntity<?> getPassengerBookings(@RequestParam String userEmail) {
        try {
            User passengerUser = userRepository.findByEmail(userEmail);
            if (passengerUser == null) {
                return ResponseEntity.badRequest().body("Passenger user not found. Please ensure you are logged in as a passenger.");
            }
            if (!"PASSENGER".equals(passengerUser.getRole())) {
                return ResponseEntity.badRequest().body("Only passengers can view their bookings.");
            }
            List<BookingResponseDTO> bookings = bookingService.getPassengerBookingsSortedByDate(passengerUser);
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updatePassengerProfile(@Valid @RequestBody PassengerProfileUpdateRequest request, @RequestParam String userEmail) {
        try {
            User passengerUser = userRepository.findByEmail(userEmail);
            if (passengerUser == null) {
                return ResponseEntity.badRequest().body("Passenger user not found. Please ensure you are logged in as a passenger.");
            }
            if (!"PASSENGER".equals(passengerUser.getRole())) {
                return ResponseEntity.badRequest().body("Only passengers can update their profile.");
            }
            passengerService.updatePassengerProfile(passengerUser.getPassenger().getId(), request);
            return ResponseEntity.ok("Passenger profile updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

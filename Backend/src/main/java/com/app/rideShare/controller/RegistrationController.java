package com.app.rideShare.controller;

import com.app.rideShare.dto.DriverRegistrationRequest;
import com.app.rideShare.dto.PassengerRegistrationRequest;
import com.app.rideShare.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/register")
@CrossOrigin(origins="http://localhost:4200")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @PostMapping("/passenger")
    public ResponseEntity<?> registerPassenger(@RequestBody PassengerRegistrationRequest request) {
        try {
            registrationService.registerPassenger(request);
            return ResponseEntity.ok("Passenger registered successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/driver")
    public ResponseEntity<?> registerDriver(@RequestBody DriverRegistrationRequest request) {
        try {
            registrationService.registerDriver(request);
            return ResponseEntity.ok("Driver registered successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

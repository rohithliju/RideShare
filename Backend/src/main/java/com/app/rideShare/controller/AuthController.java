package com.app.rideShare.controller;

import com.app.rideShare.dto.LoginRequest;
import com.app.rideShare.dto.LoginResponse;
import com.app.rideShare.modal.User;
import com.app.rideShare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins="http://localhost:4200")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Value("${driver.default.password}")
    private String defaultPassword;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            User user = userRepository.findByEmail(loginRequest.getUsername());
            
            if (user == null) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                return ResponseEntity.badRequest().body("Invalid password");
            }
            
            
            if (!"ACTIVE".equals(user.getStatus())) {
                
                if ("DRIVER".equals(user.getRole()) && user.getDriver() != null) {
                    
                    if (passwordEncoder.matches(defaultPassword, user.getPassword())) {
                        
                        LoginResponse response = new LoginResponse();
                        response.setUser(user);
                        response.setMessage("Login successful. Please change your default password to activate your account.");
                        
                        return ResponseEntity.ok(response);
                    }
                }
                return ResponseEntity.badRequest().body("Account is not active");
            }
            
            LoginResponse response = new LoginResponse();
            response.setUser(user);
            response.setMessage("Login successful");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Login failed: " + e.getMessage());
        }
    }
}

package com.app.rideShare.service;

import com.app.rideShare.dto.DriverRegistrationRequest;
import com.app.rideShare.dto.PassengerRegistrationRequest;
import com.app.rideShare.modal.Driver;
import com.app.rideShare.modal.Passenger;
import com.app.rideShare.modal.User;
import com.app.rideShare.repository.DriverRepository;
import com.app.rideShare.repository.PassengerRepository;
import com.app.rideShare.repository.UserRepository;
import com.app.rideShare.repository.AuditLogRepository;
import com.app.rideShare.modal.AuditLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
public class RegistrationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PassengerRepository passengerRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditLogRepository auditLogRepository;

    public User registerPassenger(PassengerRegistrationRequest request) throws Exception {
        if (userRepository.findByEmail(request.getEmail()) != null) {
            throw new Exception("Email already exists");
        }
        if (passengerRepository.existsByMobile(request.getMobile())) {
            throw new Exception("Mobile number already exists");
        }

        Passenger passenger = new Passenger();
        passenger.setName(request.getName());
        passenger.setEmail(request.getEmail());
        passenger.setMobile(request.getMobile());
        passenger.setCity(request.getCity());
        passenger.setRegistrationStatus("ACTIVE");
        passenger.setPassengerId(generateUniquePassengerId());
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        passenger.setPassword(encodedPassword);

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(encodedPassword);
        user.setRole("PASSENGER");
        user.setStatus("ACTIVE");
        user.setPassenger(passenger);

        User savedUser = userRepository.save(user);

        
        AuditLog log = new AuditLog("CREATE", "Passenger", "Passenger registered with email: " + request.getEmail());
        auditLogRepository.save(log);

        return savedUser;
    }

    public User registerDriver(DriverRegistrationRequest request) throws Exception {
        if (userRepository.findByEmail(request.getEmail()) != null) {
            throw new Exception("Email already exists");
        }
        if (driverRepository.existsByMobile(request.getMobile())) {
            throw new Exception("Mobile number already exists");
        }
        if (driverRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new Exception("License number already exists");
        }

        
        if (!request.getLicenseNumber().matches("^LI\\d{7}$")) {
            throw new Exception("License number must start with 'LI' followed by 7 digits.");
        }

        Driver driver = new Driver();
        driver.setDriverName(request.getDriverName());
        driver.setEmail(request.getEmail());
        driver.setMobile(request.getMobile());
        driver.setLicenseNumber(request.getLicenseNumber());
        driver.setVehicleMake(request.getVehicleMake());
        driver.setVehicleModel(request.getVehicleModel());
        driver.setAvailableSeats(request.getAvailableSeats());
        driver.setRegistrationStatus("ACTIVE");
        driver.setDriverId(generateUniqueDriverId());
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        driver.setPassword(encodedPassword);
        driver.setEarnings(BigDecimal.ZERO);

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(encodedPassword);
        user.setRole("DRIVER");
        user.setStatus("ACTIVE");
        user.setDriver(driver);

        User savedUser = userRepository.save(user);

        
        AuditLog log = new AuditLog("CREATE", "Driver", "Driver registered with email: " + request.getEmail());
        auditLogRepository.save(log);

        return savedUser;
    }


    private int generateUniqueDriverId() {
        int driverId;
        do {
            driverId = 1000000 + new Random().nextInt(9000000);
        } while (driverRepository.existsByDriverId(driverId));
        return driverId;
    }

    private int generateUniquePassengerId() {
        int passengerId;
        do {
            passengerId = 1000000 + new Random().nextInt(9000000);
        } while (passengerRepository.existsByPassengerId(passengerId));
        return passengerId;
    }
}

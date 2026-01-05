package com.app.rideShare.service;

import com.app.rideShare.dto.DriverDTO;
import com.app.rideShare.dto.PasswordChangeRequest;
import com.app.rideShare.modal.AuditLog;
import com.app.rideShare.modal.Driver;
import com.app.rideShare.modal.User;
import com.app.rideShare.modal.Ride;
import com.app.rideShare.modal.Booking;
import com.app.rideShare.repository.AuditLogRepository;
import com.app.rideShare.repository.DriverRepository;
import com.app.rideShare.repository.UserRepository;
import com.app.rideShare.repository.RatingRepository;
import com.app.rideShare.repository.RideRepository;
import com.app.rideShare.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Service
public class DriverService {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Value("${driver.default.password}")
    private String defaultPassword;

    @Transactional
    public User createDriverByAdmin(DriverDTO driverDTO) throws Exception {
       
        if (!driverDTO.getLicenseNumber().matches("^LI\\d{7}$")) {
            throw new Exception("License number must start with 'LI' followed by 7 digits.");
        }

        if (userRepository.findByEmail(driverDTO.getEmail()) != null) {
            throw new Exception("Email already exists");
        }
        if (driverRepository.existsByMobile(driverDTO.getMobile())) {
            throw new Exception("Mobile number already exists");
        }
        if (driverRepository.existsByLicenseNumber(driverDTO.getLicenseNumber())) {
            throw new Exception("License number already exists");
        }

        Driver driver = new Driver();
        driver.setDriverName(driverDTO.getDriverName());
        driver.setEmail(driverDTO.getEmail());
        driver.setMobile(driverDTO.getMobile());
        driver.setLicenseNumber(driverDTO.getLicenseNumber());
        driver.setVehicleMake(driverDTO.getVehicleMake());
        driver.setVehicleModel(driverDTO.getVehicleModel());
        driver.setAvailableSeats(driverDTO.getAvailableSeats());
        driver.setRegistrationStatus("INACTIVE");
        driver.setDriverId(generateUniqueDriverId());
        String encodedPassword = passwordEncoder.encode(defaultPassword);
        driver.setPassword(encodedPassword);
        driver.setEarnings(BigDecimal.ZERO);

        User user = new User();
        user.setEmail(driverDTO.getEmail());
        user.setPassword(encodedPassword);
        user.setRole("DRIVER");
        user.setStatus("INACTIVE");
        user.setDriver(driver);

        User savedUser = userRepository.save(user);

        
        AuditLog log = new AuditLog("CREATE", "Driver", "Driver created with ID: " + driver.getDriverId());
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

    public List<Driver> getAllDrivers() {
        return driverRepository.findByRegistrationStatus("ACTIVE");
    }

    public List<Driver> getAllDriversWithStatus() {
        return driverRepository.findAll();
    }

    public List<Driver> getAllDriversWithStatusSortedByAvgRating() {
        return driverRepository.findAll(Sort.by(Sort.Direction.DESC, "avgRating"));
    }

    public List<Driver> getAllDriversWithStatusSortedByRegistrationTime() {
        return driverRepository.findAll(Sort.by(Sort.Direction.DESC, "createdOn"));
    }

    public List<Driver> getAllDriversSortedByAvgRating() {
        return driverRepository.findByRegistrationStatus("ACTIVE", Sort.by(Sort.Direction.DESC, "avgRating"));
    }

    public List<Driver> getAllDriversSortedByRegistrationTime() {
        return driverRepository.findByRegistrationStatus("ACTIVE", Sort.by(Sort.Direction.DESC, "createdOn"));
    }

    @Transactional
    public void terminateDriver(Integer driverId) throws Exception {
        Driver driver = driverRepository.findByDriverId(driverId);
        if (driver == null) {
            throw new Exception("Driver not found");
        }

        if (driver.getTotalRides() > 10 && driver.getEarnings().compareTo(new BigDecimal("5000")) > 0 && driver.getAvgRating() < 3.0) {
            
            deactivateDriver(driverId, "low performance termination");
        } else {
            throw new Exception("Driver does not meet termination criteria.");
        }
    }

    @Transactional
    public Driver updateDriverProfile(Integer driverId, DriverDTO driverDTO) throws Exception {
        Driver driver = driverRepository.findByDriverId(driverId);
        if (driver == null) {
            throw new Exception("Driver not found");
        }

       
        boolean emailChanged = !driver.getEmail().equals(driverDTO.getEmail());
        String oldEmail = driver.getEmail();

        if (emailChanged) {
            User existingUser = userRepository.findByEmail(driverDTO.getEmail());
            if (existingUser != null) {
                User currentUser = userRepository.findByEmail(oldEmail);
                if (currentUser == null || !existingUser.getId().equals(currentUser.getId())) {
                    throw new Exception("Email already exists for another user");
                }
            }
        }

        driver.setDriverName(driverDTO.getDriverName());
        driver.setEmail(driverDTO.getEmail());
        driver.setMobile(driverDTO.getMobile());
        driver.setVehicleMake(driverDTO.getVehicleMake());
        driver.setVehicleModel(driverDTO.getVehicleModel());
        driver.setAvailableSeats(driverDTO.getAvailableSeats());

        Driver updatedDriver = driverRepository.save(driver);

        if (emailChanged) {
            User user = userRepository.findByEmail(oldEmail);
            if (user != null) {
                user.setEmail(driverDTO.getEmail());
                userRepository.save(user);
            }
        }

        return updatedDriver;
    }



    @Transactional
    public void changePassword(User user, String oldPassword, String newPassword) throws Exception {
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new Exception("Incorrect old password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setStatus("ACTIVE");

        Driver driver = user.getDriver();
        if (driver != null) {
                    driver.setRegistrationStatus("ACTIVE");
        if (driver.getEarnings() == null) {
            driver.setEarnings(BigDecimal.ZERO);
        }
        driverRepository.save(driver);
        }

        userRepository.save(user);

        AuditLog log = new AuditLog("UPDATE", "User", "User " + user.getEmail() + " changed password and activated account.");
        auditLogRepository.save(log);
    }

    @Transactional
    public void changePassword(Integer driverId, PasswordChangeRequest request) throws Exception {
        Driver driver = driverRepository.findByDriverId(driverId);
        if (driver == null) {
            throw new Exception("Driver not found");
        }

        User user = userRepository.findByEmail(driver.getEmail());
        if (user == null) {
            throw new Exception("User not found");
        }

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new Exception("Incorrect old password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setStatus("ACTIVE");

        driver.setRegistrationStatus("ACTIVE");
        if (driver.getEarnings() == null) {
            driver.setEarnings(BigDecimal.ZERO);
        }
        
        driverRepository.save(driver);
        userRepository.save(user);

        AuditLog log = new AuditLog("UPDATE", "User", "Driver " + driver.getDriverId() + " changed password and activated account.");
        auditLogRepository.save(log);
    }

    public long getTotalRatingsForDriver(Driver driver) {
        return ratingRepository.countByDriver(driver);
    }
    
    @Transactional
    public void deactivateDriver(Integer driverId, String reason) throws Exception {
        Driver driver = driverRepository.findByDriverId(driverId);
        if (driver == null) {
            throw new Exception("Driver not found");
        }
        
        int cancelledRidesCount = cancelAllActiveRidesForDriver(driver, reason);
        int cancelledPendingRidesCount = cancelAllPendingRidesForDriver(driver, reason);
        
        driver.setRegistrationStatus("INACTIVE");
        driverRepository.save(driver);

        User user = userRepository.findByEmail(driver.getEmail());
        if (user != null) {
            user.setStatus("INACTIVE");
            userRepository.save(user);
        }

        AuditLog log = new AuditLog("UPDATE", "Driver", 
            "Driver" + driver.getDriverId() + "deactivated" + reason + "." + cancelledRidesCount + " active rides and " + cancelledPendingRidesCount + "pending rides cancelled.");
        auditLogRepository.save(log);
    }
    
    private int cancelAllActiveRidesForDriver(Driver driver, String reason) {
        List<Ride> activeRides = rideRepository.findByDriverAndRideStatusIn(driver, List.of("NOT_STARTED", "IN_PROGRESS"));
        
        for (Ride ride : activeRides) {
            ride.setRideStatus("CANCELLED");
            ride.setRegistrationStatus("INACTIVE");
            
            List<Booking> bookings = bookingRepository.findByRide(ride);
            for (Booking booking : bookings) {
                if (!"CANCELLED".equals(booking.getBookingStatus())) {
                    booking.setBookingStatus("CANCELLED");
                    bookingRepository.save(booking);
                    
                    AuditLog bookingLog = new AuditLog("UPDATE", "Booking", 
                        "Booking " + booking.getId() + " cancelled due to " + reason + ". Passenger: " + booking.getPassenger().getName());
                    auditLogRepository.save(bookingLog);
                }
            }
            
            rideRepository.save(ride);
            
            
            AuditLog rideLog = new AuditLog("UPDATE", "Ride", 
                "Ride " + ride.getId() + " cancelled due to " + reason + ". Driver: " + driver.getDriverName());
            auditLogRepository.save(rideLog);
        }
        
        return activeRides.size();
    }

    private int cancelAllPendingRidesForDriver(Driver driver, String reason) {
        // Find all rides for this driver that are pending approval (INACTIVE registration status)
        List<Ride> allDriverRides = rideRepository.findByDriver(driver);
        int cancelledCount = 0;
        
        for (Ride ride : allDriverRides) {
            // Cancel rides that are pending approval (INACTIVE status and not already cancelled)
            if ("INACTIVE".equals(ride.getRegistrationStatus()) && 
                !"CANCELLED".equals(ride.getRideStatus()) &&
                !ride.isCancellationRequested()) {
                
                ride.setRideStatus("CANCELLED");
                ride.setRegistrationStatus("INACTIVE");
                
                List<Booking> bookings = bookingRepository.findByRide(ride);
                for (Booking booking : bookings) {
                    if (!"CANCELLED".equals(booking.getBookingStatus())) {
                        booking.setBookingStatus("CANCELLED");
                        bookingRepository.save(booking);
                        
                        AuditLog bookingLog = new AuditLog("UPDATE", "Booking", 
                            "Booking " + booking.getId() + " cancelled due to " + reason + ". Passenger: " + booking.getPassenger().getName());
                        auditLogRepository.save(bookingLog);
                    }
                }
                
                rideRepository.save(ride);
                
                AuditLog rideLog = new AuditLog("UPDATE", "Ride", 
                    "Ride " + ride.getId() + " cancelled due to " + reason + ". Driver: " + driver.getDriverName());
                auditLogRepository.save(rideLog);
                
                cancelledCount++;
            }
        }
        
        return cancelledCount;
    }
}

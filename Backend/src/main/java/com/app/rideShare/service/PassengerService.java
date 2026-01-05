package com.app.rideShare.service;

import com.app.rideShare.dto.PassengerProfileUpdateRequest;
import com.app.rideShare.modal.Passenger;
import com.app.rideShare.modal.User;
import com.app.rideShare.repository.PassengerRepository;
import com.app.rideShare.repository.UserRepository;
import com.app.rideShare.repository.AuditLogRepository;
import com.app.rideShare.modal.AuditLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PassengerService {

    @Autowired
    private PassengerRepository passengerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    public void deactivatePassenger(User user) throws Exception {
        if (!"PASSENGER".equals(user.getRole())) {
            throw new Exception("User is not a passenger");
        }

        Passenger passenger = user.getPassenger();
        if (passenger == null) {
            throw new Exception("Passenger not found for the authenticated user");
        }

        passenger.setRegistrationStatus("INACTIVE");
        passengerRepository.save(passenger);

        user.setStatus("INACTIVE");
        userRepository.save(user);

        
        AuditLog log = new AuditLog("UPDATE", "Passenger", "Passenger " + user.getEmail() + " deactivated account.");
        auditLogRepository.save(log);
    }

    public List<Passenger> getAllPassengers() {
        return passengerRepository.findByRegistrationStatus("ACTIVE");
    }

    public List<Passenger> getAllPassengersSortedByTotalRides() {
        return passengerRepository.findByRegistrationStatus("ACTIVE", Sort.by(Sort.Direction.DESC, "totalRides"));
    }

    public Passenger updatePassengerProfile(Long passengerId, PassengerProfileUpdateRequest request) throws Exception {
        Passenger passenger = passengerRepository.findById(passengerId)
                .orElseThrow(() -> new Exception("Passenger not found"));

        
        if (!request.isValidMobile()) {
            throw new Exception("Mobile number must be exactly 10 digits");
        }

        boolean emailChanged = !passenger.getEmail().equals(request.getEmail());
        String oldEmail = passenger.getEmail();

        if (emailChanged) {
            User existingUser = userRepository.findByEmail(request.getEmail());
            if (existingUser != null) {
                User currentUser = userRepository.findByEmail(oldEmail);
                if (currentUser == null || !existingUser.getId().equals(currentUser.getId())) {
                    throw new Exception("Email already exists for another user");
                }
            }
        }

        passenger.setName(request.getName());
        passenger.setEmail(request.getEmail());
        passenger.setMobile(request.getMobile());
        passenger.setCity(request.getCity());

        try {
            Passenger updatedPassenger = passengerRepository.save(passenger);

            if (emailChanged) {
                User user = userRepository.findByEmail(oldEmail);
                if (user != null) {
                    user.setEmail(request.getEmail());
                    userRepository.save(user);
                }
            }

            AuditLog log = new AuditLog("UPDATE", "Passenger", "Passenger " + updatedPassenger.getEmail() + " updated profile.");
            auditLogRepository.save(log);

            return updatedPassenger;
        } catch (Exception e) {
            throw new Exception("Failed to update passenger profile: " + e.getMessage());
        }
    }
}

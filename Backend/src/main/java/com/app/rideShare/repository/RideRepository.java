package com.app.rideShare.repository;

import com.app.rideShare.modal.Ride;
import com.app.rideShare.modal.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByRegistrationStatus(String registrationStatus);

    List<Ride> findByRegistrationStatus(String registrationStatus, Sort sort);
    
    List<Ride> findByDriver(Driver driver);
    
    List<Ride> findByDriverAndRegistrationStatus(Driver driver, String registrationStatus, Sort sort);
    
    List<Ride> findByDriverAndRideStatusIn(Driver driver, List<String> rideStatuses);
}

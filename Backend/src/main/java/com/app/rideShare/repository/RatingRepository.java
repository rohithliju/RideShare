package com.app.rideShare.repository;

import com.app.rideShare.modal.Rating;
import com.app.rideShare.modal.Ride;
import com.app.rideShare.modal.Passenger;
import com.app.rideShare.modal.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    boolean existsByRideAndPassenger(Ride ride, Passenger passenger);
    List<Rating> findByPassenger(Passenger passenger);
    long countByDriver(Driver driver); 
}

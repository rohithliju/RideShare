package com.app.rideShare.repository;

import com.app.rideShare.modal.Booking;
import com.app.rideShare.modal.Passenger;
import com.app.rideShare.modal.Ride;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByRide(Ride ride);

    List<Booking> findByPassengerOrderByCreatedOnDesc(Passenger passenger);
}

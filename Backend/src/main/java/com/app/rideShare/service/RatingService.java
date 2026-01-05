package com.app.rideShare.service;

import com.app.rideShare.repository.RatingRepository;
import com.app.rideShare.repository.RideRepository;
import com.app.rideShare.repository.BookingRepository;
import com.app.rideShare.repository.DriverRepository;
import com.app.rideShare.repository.AuditLogRepository;
import com.app.rideShare.modal.AuditLog;
import com.app.rideShare.modal.User;
import com.app.rideShare.modal.Passenger;
import com.app.rideShare.modal.Ride;
import com.app.rideShare.modal.Booking;
import com.app.rideShare.modal.Rating;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private BookingRepository bookingRepository;


    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    public Rating createRating(Long rideId, double ratingValue, User passengerUser) throws Exception {
        if (!"PASSENGER".equals(passengerUser.getRole())) {
            throw new Exception("User is not a passenger");
        }

        Passenger passenger = passengerUser.getPassenger();
        if (passenger == null) {
            throw new Exception("Passenger not found for the authenticated user");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!"COMPLETED".equals(ride.getRideStatus())) {
            throw new Exception("Ride is not completed");
        }

        List<Booking> bookings = bookingRepository.findByRide(ride);
        boolean passengerOnRide = bookings.stream()
                .anyMatch(booking -> booking.getPassenger().getId().equals(passenger.getId()));

        if (!passengerOnRide) {
            throw new Exception("Passenger was not on this ride");
        }

       
        boolean alreadyRated = ratingRepository.existsByRideAndPassenger(ride, passenger);
        if (alreadyRated) {
            throw new Exception("Passenger has already rated this ride");
        }

        Rating rating = new Rating();
        rating.setRide(ride);
        rating.setPassenger(passenger);
        rating.setDriver(ride.getDriver());
        rating.setRatingValue(ratingValue);

        // Update driver's average rating
                double currentAvgRating = ride.getDriver().getAvgRating();
        long totalRatings = ratingRepository.countByDriver(ride.getDriver());

        double newAvgRating;
        if (totalRatings == 0) {
            newAvgRating = ratingValue;
        } else {
            newAvgRating = ((currentAvgRating * totalRatings) + ratingValue) / (totalRatings + 1);
        }

        ride.getDriver().setAvgRating(newAvgRating);
        
        driverRepository.save(ride.getDriver());

        Rating savedRating = ratingRepository.save(rating);

        AuditLog log = new AuditLog("INSERT", "Rating", "Passenger " + passengerUser.getEmail() + " rated driver for ride " + rideId + " with " + ratingValue + " stars.");
        auditLogRepository.save(log);

        return savedRating;
    }

    public List<Rating> getPassengerRatings(User passengerUser) throws Exception {
        if (!"PASSENGER".equals(passengerUser.getRole())) {
            throw new Exception("User is not a passenger");
        }

        Passenger passenger = passengerUser.getPassenger();
        if (passenger == null) {
            throw new Exception("Passenger not found for the authenticated user");
        }

        return ratingRepository.findByPassenger(passenger);
    }

    public boolean hasPassengerRatedRide(Long rideId, User passengerUser) throws Exception {
        if (!"PASSENGER".equals(passengerUser.getRole())) {
            throw new Exception("User is not a passenger");
        }

        Passenger passenger = passengerUser.getPassenger();
        if (passenger == null) {
            throw new Exception("Passenger not found for the authenticated user");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        return ratingRepository.existsByRideAndPassenger(ride, passenger);
    }
}

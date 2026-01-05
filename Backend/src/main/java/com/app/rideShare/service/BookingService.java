package com.app.rideShare.service;

import com.app.rideShare.repository.BookingRepository;
import com.app.rideShare.repository.DriverRepository;
import com.app.rideShare.repository.RideRepository;
import com.app.rideShare.repository.AuditLogRepository;
import com.app.rideShare.dto.BookingResponseDTO;
import com.app.rideShare.modal.AuditLog;
import com.app.rideShare.modal.Driver;
import com.app.rideShare.modal.User;
import com.app.rideShare.modal.Ride;
import com.app.rideShare.modal.Booking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RideRepository rideRepository;

    

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    public Booking createBooking(Long rideId, User passengerUser) throws Exception {
        if (!"PASSENGER".equals(passengerUser.getRole())) {
            throw new Exception("User is not a passenger");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!"ACTIVE".equals(ride.getRegistrationStatus())) {
            throw new Exception("Ride is not active");
        }

        if (!"NOT_STARTED".equals(ride.getRideStatus())) {
            throw new Exception("Cannot book rides that are already in progress or completed");
        }

        if (ride.getAvailableSeats() <= 0) {
            throw new Exception("No available seats");
        }

        Booking booking = new Booking();
        booking.setRide(ride);
        booking.setPassenger(passengerUser.getPassenger());
        booking.setSeatsBooked(1); 
        booking.setBookingStatus("CONFIRMED");

        ride.setAvailableSeats(ride.getAvailableSeats() - 1);

        
        Driver driver = ride.getDriver();
        BigDecimal earnings = driver.getEarnings();
        if (earnings == null) {
            earnings = BigDecimal.ZERO;
        }
        earnings = earnings.add(ride.getFarePerSeat());
        driver.setEarnings(earnings);

        rideRepository.save(ride);
        driverRepository.save(driver); 
        Booking savedBooking = bookingRepository.save(booking);

        
        AuditLog log = new AuditLog("CREATE", "Booking", "Passenger " + passengerUser.getEmail() + " booked ride " + rideId);
        auditLogRepository.save(log);

        return savedBooking;
    }

    public List<BookingResponseDTO> getPassengerBookingsSortedByDate(User passengerUser) throws Exception {
        if (!"PASSENGER".equals(passengerUser.getRole())) {
            throw new Exception("User is not a passenger");
        }
        List<Booking> bookings = bookingRepository.findByPassengerOrderByCreatedOnDesc(passengerUser.getPassenger());
        return bookings.stream()
                .map(BookingResponseDTO::new)
                .collect(java.util.stream.Collectors.toList());
    }
}

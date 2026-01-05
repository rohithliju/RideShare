package com.app.rideShare.service;

import com.app.rideShare.dto.RideCreationRequest;
import com.app.rideShare.dto.RideUpdateRequest;
import com.app.rideShare.dto.RideResponseDTO;
import com.app.rideShare.dto.DriverResponseDTO;
import com.app.rideShare.modal.AuditLog;
import com.app.rideShare.modal.Booking;
import com.app.rideShare.modal.Driver;
import com.app.rideShare.modal.Passenger;
import com.app.rideShare.modal.Ride;
import com.app.rideShare.modal.User;
import com.app.rideShare.repository.AuditLogRepository;
import com.app.rideShare.repository.BookingRepository;
import com.app.rideShare.repository.DriverRepository;
import com.app.rideShare.repository.PassengerRepository;
import com.app.rideShare.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private PassengerRepository passengerRepository;

    public Ride createRide(RideCreationRequest request, User driverUser) throws Exception {
        if (!"DRIVER".equals(driverUser.getRole())) {
            throw new Exception("User is not a driver");
        }

        Ride ride = new Ride();
        ride.setSource(request.getSource());
        ride.setDestination(request.getDestination());
        ride.setDepartureTime(request.getDepartureTime());
        ride.setDistance(request.getDistance());
        ride.setFarePerSeat(request.getFarePerSeat());
        ride.setAvailableSeats(request.getAvailableSeats());
        ride.setDriver(driverUser.getDriver());
        ride.setRideStatus("NOT_STARTED"); 
        ride.setRegistrationStatus("INACTIVE"); 

        
        AuditLog log = new AuditLog("CREATE", "Ride", "Ride created by driver " + driverUser.getEmail() + ". Waiting for admin approval.");
        auditLogRepository.save(log);

        return rideRepository.save(ride);
    }

    public void updateRideRegistrationStatus(Long rideId, String status) throws Exception {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        String oldStatus = ride.getRegistrationStatus();

        
        if (ride.isCancellationRequested() && "ACTIVE".equals(ride.getRegistrationStatus())) {
            if ("APPROVED".equalsIgnoreCase(status)) {
                ride.setRegistrationStatus("INACTIVE"); 
                ride.setCancellationRequested(false);

                
                List<Booking> bookings = bookingRepository.findByRide(ride);
                Driver driver = ride.getDriver();
                if (driver != null) {
                    for (Booking booking : bookings) {
                        driver.setEarnings(driver.getEarnings().subtract(ride.getFarePerSeat().multiply(BigDecimal.valueOf(booking.getSeatsBooked()))));
                        booking.setBookingStatus("CANCELLED");
                        bookingRepository.save(booking);
                    }
                    driverRepository.save(driver);
                }

                auditLogRepository.save(new AuditLog("UPDATE", "Ride", "Ride " + rideId + " cancellation approved. Status changed from " + oldStatus + " to INACTIVE"));
            } else if ("REJECTED".equalsIgnoreCase(status)) {
                ride.setCancellationRequested(false);
                auditLogRepository.save(new AuditLog("UPDATE", "Ride", "Ride " + rideId + " cancellation rejected. Status remains " + oldStatus));
            } else {
                throw new Exception("Invalid status for cancellation request");
            }
        } else {
            
            if (!"INACTIVE".equals(ride.getRegistrationStatus())) {
                throw new Exception("Ride has already been reviewed");
            }

            if ("APPROVED".equalsIgnoreCase(status)) {
                ride.setRegistrationStatus("ACTIVE");
                auditLogRepository.save(new AuditLog("UPDATE", "Ride", "Ride " + rideId + " approved. Status changed from " + oldStatus + " to ACTIVE"));
            } else if ("REJECTED".equalsIgnoreCase(status)) {
                ride.setRegistrationStatus("REJECTED");
                auditLogRepository.save(new AuditLog("UPDATE", "Ride", "Ride " + rideId + " rejected. Status changed from " + oldStatus + " to REJECTED"));
            } else {
                throw new Exception("Invalid status");
            }
        }

        rideRepository.save(ride);
    }

    public Ride updateRideStatus(Long rideId, String status, User driverUser) throws Exception {
        if (!"DRIVER".equals(driverUser.getRole())) {
            throw new Exception("User is not a driver");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!ride.getDriver().getId().equals(driverUser.getDriver().getId())) {
            throw new Exception("User is not the driver of this ride");
        }

        ride.setRideStatus(status);

        if ("COMPLETED".equalsIgnoreCase(status)) {
            
            Driver driver = driverUser.getDriver();
            if(driver==null){ throw new Exception("Driver not found for the authenticated user");}
            driver.setTotalRides(driver.getTotalRides() + 1);
            driverRepository.save(driver); 

            
            List<Booking> bookings = bookingRepository.findByRide(ride);
            for (Booking booking : bookings) {
                if (!"CANCELLED".equalsIgnoreCase(booking.getBookingStatus())) {
                    Passenger passenger = booking.getPassenger();
                    passenger.setTotalRides(passenger.getTotalRides() + 1);
                    passengerRepository.save(passenger); 
                }
            }
        }

        Ride savedRide = rideRepository.save(ride);

        AuditLog log = new AuditLog("UPDATE", "Ride", "Driver " + driverUser.getEmail() + " updated ride " + rideId + " status to " + status);
        auditLogRepository.save(log);

        return savedRide;
    }

    public Ride updateRideDetails(Long rideId, RideUpdateRequest request, User driverUser) throws Exception {
        if (!"DRIVER".equals(driverUser.getRole())) {
            throw new Exception("User is not a driver");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!ride.getDriver().getId().equals(driverUser.getDriver().getId())) {
            throw new Exception("User is not the driver of this ride");
        }

        ride.setPendingSource(request.getSource());
        ride.setPendingDestination(request.getDestination());
        ride.setPendingDepartureTime(request.getDepartureTime());
        ride.setPendingFarePerSeat(request.getFarePerSeat());
        ride.setPendingDistance(request.getDistance());
        ride.setPendingAvailableSeats(request.getAvailableSeats());
        ride.setUpdateRequestStatus("PENDING");
        ride.setRegistrationStatus("INACTIVE"); 

        AuditLog log = new AuditLog("UPDATE", "Ride", "Ride " + rideId + " update requested by driver " + driverUser.getEmail() + ". Waiting for admin approval.");
        auditLogRepository.save(log);

        return rideRepository.save(ride);
    }

    public void requestRideCancellation(Long rideId, User user) throws Exception {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!ride.getDriver().getId().equals(user.getDriver().getId())) {
            throw new Exception("User is not the driver of this ride");
        }

        ride.setCancellationRequested(true);
        rideRepository.save(ride);

        auditLogRepository.save(new AuditLog("UPDATE", "Ride", "Ride " + rideId + " cancellation requested by driver " + user.getEmail() + "."));
    }

    private DriverResponseDTO convertToDriverResponseDTO(Driver driver) {
        if (driver == null) {
            return null;
        }
        return new DriverResponseDTO(
                driver.getDriverId(), 
                driver.getDriverName(),
                driver.getVehicleMake(),
                driver.getVehicleModel()
        );
    }

    private RideResponseDTO convertToRideResponseDTO(Ride ride) {
        if (ride == null) {
            return null;
        }
        RideResponseDTO rideDTO = new RideResponseDTO(
                ride.getId(),
                ride.getSource(),
                ride.getDestination(),
                ride.getDepartureTime(),
                ride.getDistance(),
                ride.getFarePerSeat(),
                ride.getRegistrationStatus(), 
                convertToDriverResponseDTO(ride.getDriver())
        );
        
        rideDTO.setAvailableSeats(ride.getAvailableSeats());
        rideDTO.setRideStatus(ride.getRideStatus());
        rideDTO.setCreatedOn(ride.getCreatedOn());
        if (ride.getDriver() != null) {
            rideDTO.setDriverRating(ride.getDriver().getAvgRating());
        }
        
        return rideDTO;
    }

    private RideResponseDTO convertToPendingUpdateRideResponseDTO(Ride ride) {
        if (ride == null) {
            return null;
        }
        RideResponseDTO rideDTO = new RideResponseDTO(
                ride.getId(),
                ride.getPendingSource() != null ? ride.getPendingSource() : ride.getSource(),
                ride.getPendingDestination() != null ? ride.getPendingDestination() : ride.getDestination(),
                ride.getPendingDepartureTime() != null ? ride.getPendingDepartureTime() : ride.getDepartureTime(),
                ride.getPendingDistance() != null ? ride.getPendingDistance() : ride.getDistance(),
                ride.getPendingFarePerSeat() != null ? ride.getPendingFarePerSeat() : ride.getFarePerSeat(),
                ride.getRegistrationStatus(),
                convertToDriverResponseDTO(ride.getDriver())
        );
        
        rideDTO.setAvailableSeats(ride.getPendingAvailableSeats() != null ? ride.getPendingAvailableSeats() : ride.getAvailableSeats());
        rideDTO.setRideStatus(ride.getRideStatus());
        rideDTO.setCreatedOn(ride.getCreatedOn());
        if (ride.getDriver() != null) {
            rideDTO.setDriverRating(ride.getDriver().getAvgRating());
        }
        
        return rideDTO;
    }

    public List<RideResponseDTO> getPendingRides() {
        return rideRepository.findByRegistrationStatus("INACTIVE").stream()
                .filter(ride -> !ride.isCancellationRequested() && "NONE".equals(ride.getUpdateRequestStatus()))
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getPendingUpdateRequests() {
        return rideRepository.findByRegistrationStatus("INACTIVE").stream()
                .filter(ride -> "PENDING".equals(ride.getUpdateRequestStatus()))
                .map(this::convertToPendingUpdateRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getPendingCancellationRequests() {
        return rideRepository.findByRegistrationStatus("ACTIVE").stream()
                .filter(ride -> ride.isCancellationRequested())
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getAllActiveRides() {
        return rideRepository.findByRegistrationStatus("ACTIVE").stream()
                .filter(ride -> "NOT_STARTED".equals(ride.getRideStatus()))
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getAllActiveRidesSortedByFare() {
        return rideRepository.findByRegistrationStatus("ACTIVE", Sort.by(Sort.Direction.DESC, "farePerSeat")).stream()
                .filter(ride -> "NOT_STARTED".equals(ride.getRideStatus()))
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getAllActiveRidesSortedByDistance() {
        return rideRepository.findByRegistrationStatus("ACTIVE", Sort.by(Sort.Direction.DESC, "distance")).stream()
                .filter(ride -> "NOT_STARTED".equals(ride.getRideStatus()))
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public void approveRideUpdate(Long rideId) throws Exception {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!"PENDING".equals(ride.getUpdateRequestStatus())) {
            throw new Exception("No pending update request for this ride.");
        }

        if (ride.getPendingSource() != null) {
            ride.setSource(ride.getPendingSource());
        }
        if (ride.getPendingDestination() != null) {
            ride.setDestination(ride.getPendingDestination());
        }
        if (ride.getPendingDepartureTime() != null) {
            ride.setDepartureTime(ride.getPendingDepartureTime());
        }
        if (ride.getPendingFarePerSeat() != null) {
            ride.setFarePerSeat(ride.getPendingFarePerSeat());
        }
        if (ride.getPendingDistance() != null) {
            ride.setDistance(ride.getPendingDistance());
        }
        if (ride.getPendingAvailableSeats() != null) {
            ride.setAvailableSeats(ride.getPendingAvailableSeats());
        }

        ride.setPendingSource(null);
        ride.setPendingDestination(null);
        ride.setPendingDepartureTime(null);
        ride.setPendingFarePerSeat(null);
        ride.setPendingDistance(null);
        ride.setPendingAvailableSeats(null);
        ride.setUpdateRequestStatus("NONE");
        ride.setRegistrationStatus("ACTIVE"); 

        auditLogRepository.save(new AuditLog("UPDATE", "Ride", "Ride " + rideId + " update approved."));
        rideRepository.save(ride);
    }

    public void rejectRideUpdate(Long rideId) throws Exception {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!"PENDING".equals(ride.getUpdateRequestStatus())) {
            throw new Exception("No pending update request for this ride.");
        }

        ride.setPendingSource(null);
        ride.setPendingDestination(null);
        ride.setPendingDepartureTime(null);
        ride.setPendingFarePerSeat(null);
        ride.setPendingDistance(null);
        ride.setPendingAvailableSeats(null);
        ride.setUpdateRequestStatus("NONE");
        ride.setRegistrationStatus("ACTIVE"); 

        auditLogRepository.save(new AuditLog("UPDATE", "Ride", "Ride " + rideId + " update rejected."));
        rideRepository.save(ride);
    }

    public void approveCancellation(Long rideId) throws Exception {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!ride.isCancellationRequested()) {
            throw new Exception("Ride is not requested for cancellation");
        }

        if (!"ACTIVE".equals(ride.getRegistrationStatus())) {
            throw new Exception("Ride is not active");
        }

        
        List<Booking> bookings = bookingRepository.findByRide(ride);
        Driver driver = ride.getDriver();
        BigDecimal totalEarningsToDeduct = BigDecimal.ZERO;
        
        if (driver != null) {
            for (Booking booking : bookings) {
                BigDecimal bookingEarnings = ride.getFarePerSeat().multiply(BigDecimal.valueOf(booking.getSeatsBooked()));
                totalEarningsToDeduct = totalEarningsToDeduct.add(bookingEarnings);
                driver.setEarnings(driver.getEarnings().subtract(bookingEarnings));
                booking.setBookingStatus("CANCELLED");
                bookingRepository.save(booking);
            }
            driverRepository.save(driver);
        }

        
        ride.setRegistrationStatus("INACTIVE");
        ride.setCancellationRequested(true);
        Ride savedRide = rideRepository.save(ride);

        
        AuditLog log = new AuditLog("UPDATE", "Ride", "Ride " + rideId + " cancellation approved. Earnings deducted: " + totalEarningsToDeduct);
        auditLogRepository.save(log);
    }

    public void rejectCancellation(Long rideId) throws Exception {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new Exception("Ride not found"));

        if (!ride.isCancellationRequested() || !"ACTIVE".equals(ride.getRegistrationStatus())) {
            throw new Exception("No pending cancellation request for this ride.");
        }

        ride.setCancellationRequested(false);
        

        auditLogRepository.save(new AuditLog("UPDATE", "Ride", "Ride " + rideId + " cancellation rejected."));
        rideRepository.save(ride);
    }

    public List<RideResponseDTO> getCancelledRides() {
        return rideRepository.findByRegistrationStatus("INACTIVE").stream()
                .filter(ride -> ride.isCancellationRequested())
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getRidesByDriver(Driver driver) {
        return rideRepository.findByDriver(driver).stream()
                .filter(ride -> "ACTIVE".equals(ride.getRegistrationStatus()))
                .filter(ride -> !"COMPLETED".equals(ride.getRideStatus())) 
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getAllRidesByDriver(Driver driver) {
        return rideRepository.findByDriver(driver).stream()
                .filter(ride -> "ACTIVE".equals(ride.getRegistrationStatus()))
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getRidesByDriverSortedByFare(Driver driver) {
        return rideRepository.findByDriverAndRegistrationStatus(driver, "ACTIVE", Sort.by(Sort.Direction.DESC, "farePerSeat")).stream()
                .filter(ride -> !"COMPLETED".equals(ride.getRideStatus())) 
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }

    public List<RideResponseDTO> getRidesByDriverSortedByDistance(Driver driver) {
        return rideRepository.findByDriverAndRegistrationStatus(driver, "ACTIVE", Sort.by(Sort.Direction.DESC, "distance")).stream()
                .filter(ride -> !"COMPLETED".equals(ride.getRideStatus())) 
                .map(this::convertToRideResponseDTO)
                .collect(Collectors.toList());
    }


}

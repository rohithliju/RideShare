package com.app.rideShare.dto;

import com.app.rideShare.modal.Booking;
import com.app.rideShare.modal.Ride;




public class BookingResponseDTO {
    private Long id;
    private String bookingId;
    private Long rideId;
    private Integer passengerId;
    private String bookingDate;
    private String status;
    private int seatsBooked;
    private RideResponseDTO ride;
    private String passengerName;
    private String passengerEmail;

    public BookingResponseDTO() {
    }

    public BookingResponseDTO(Booking booking) {
        this.id = booking.getId();
        this.bookingId = "BK" + String.format("%07d", booking.getId());
        this.rideId = booking.getRide().getId(); 
        this.passengerId = booking.getPassenger().getPassengerId(); 
        this.bookingDate = booking.getCreatedOn().toString();
        this.status = booking.getBookingStatus();
        this.seatsBooked = booking.getSeatsBooked();
        this.passengerName = booking.getPassenger().getName();
        this.passengerEmail = booking.getPassenger().getEmail();
        
        Ride ride = booking.getRide();
        RideResponseDTO rideDTO = new RideResponseDTO(
            ride.getId(),
            ride.getSource(),
            ride.getDestination(),
            ride.getDepartureTime(),
            ride.getDistance(),
            ride.getFarePerSeat(),
            ride.getRegistrationStatus(), 
            new DriverResponseDTO(
                ride.getDriver().getDriverId(),
                ride.getDriver().getDriverName(),
                ride.getDriver().getVehicleMake(),
                ride.getDriver().getVehicleModel()
            )
        );
        
        
        rideDTO.setAvailableSeats(ride.getAvailableSeats());
        rideDTO.setRideStatus(ride.getRideStatus());
        rideDTO.setCreatedOn(ride.getCreatedOn());
        rideDTO.setDriverRating(ride.getDriver().getAvgRating());
        
        this.ride = rideDTO;
    }

   
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public Long getRideId() {
        return rideId;
    }

    public void setRideId(Long rideId) {
        this.rideId = rideId;
    }

    public Integer getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Integer passengerId) {
        this.passengerId = passengerId;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getSeatsBooked() {
        return seatsBooked;
    }

    public void setSeatsBooked(int seatsBooked) {
        this.seatsBooked = seatsBooked;
    }

    public RideResponseDTO getRide() {
        return ride;
    }

    public void setRide(RideResponseDTO ride) {
        this.ride = ride;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPassengerEmail() {
        return passengerEmail;
    }

    public void setPassengerEmail(String passengerEmail) {
        this.passengerEmail = passengerEmail;
    }
}

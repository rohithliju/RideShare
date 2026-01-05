import { Driver, Passenger } from './user.model';

export interface Ride {
  id: number;
  rideId: string;
  driverId: number;
  source: string;
  destination: string;
  departureTime: string;
  availableSeats: number;
  fare: number;
  distance: number;
  registrationStatus: 'ACTIVE' | 'INACTIVE';
  rideStatus: 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  createdOn: string;
  modifiedOn: string;
  driver?: Driver;
}

export interface RideCreationRequest {
  source: string;
  destination: string;
  departureTime: string;
  availableSeats: number;
  farePerSeat: number;
  distance: number;
}

export interface RideUpdateRequest {
  source: string;
  destination: string;
  departureTime: string;
  availableSeats: number;
  farePerSeat: number;
  distance: number;
}

export interface RideResponseDTO {
  id: number;
  rideId: number;
  source: string;
  destination: string;
  departureTime: string;
  availableSeats: number;
  farePerSeat: number;
  distance: number;
  registrationStatus: string;
  rideStatus: string;
  driverName: string;
  driverId: number;
  vehicleMake: string;
  vehicleModel: string;
  driverRating: number;
  createdOn: string;
}

export interface Booking {
  id: number;
  bookingId: string;
  rideId: number;
  passengerId: number;
  bookingDate: string;
  status: string;
  seatsBooked: number;
  ride?: RideResponseDTO;
  passengerName: string;
  passengerEmail: string;
}

export interface Rating {
  id: number;
  ratingId: string;
  rideId: number;
  passengerId: number;
  driverId: number;
  ratingValue: number;
  ratingDate: string;
  ride?: Ride;
  passenger?: Passenger;
  driver?: Driver;
}

export interface RatingRequest {
  ratingValue: number;
}



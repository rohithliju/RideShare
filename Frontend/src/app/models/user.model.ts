export interface User {
  id: number;
  email: string;
  password: string;
  role: 'ADMIN' | 'DRIVER' | 'PASSENGER';
  status: 'ACTIVE' | 'INACTIVE';
  driver?: Driver;
  passenger?: Passenger;
  createdOn: string;
  modifiedOn: string;
}

export interface Driver {
  id: number;
  driverId: number;
  driverName: string;
  email: string;
  mobile: string;
  licenseNumber: string;
  vehicleMake: string;
  vehicleModel: string;
  availableSeats: number;
  registrationStatus: 'ACTIVE' | 'INACTIVE';
  password: string;
  earnings: number;
  avgRating: number;
  totalRides: number;
  createdOn: string;
  modifiedOn: string;
}

export interface Passenger {
  id: number;
  passengerId: number;
  name: string;
  email: string;
  mobile: number;
  city: string;
  registrationStatus: 'ACTIVE' | 'INACTIVE';
  password: string;
  totalRides: number;
  createdOn: string;
  modifiedOn: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  user: User;
  message: string;
}

export interface DriverRegistrationRequest {
  driverName: string;
  email: string;
  mobile: string;
  licenseNumber: string;
  vehicleMake: string;
  vehicleModel: string;
  availableSeats: number;
  password: string;
}

export interface PassengerRegistrationRequest {
  name: string;
  email: string;
  mobile: number;
  city: string;
  password?: string;
}

export interface PassengerProfileUpdateRequest {
  name: string;
  email: string;
  mobile: number;
  city: string;
}

export interface DriverDTO {
  driverName: string;
  email: string;
  mobile: string;
  licenseNumber: string;
  vehicleMake: string;
  vehicleModel: string;
  availableSeats: number;
}

export interface PasswordChangeRequest {
  oldPassword: string;
  newPassword: string;
}

export interface AuditLog {
  id: number;
  action: string;
  entityType: string;
  description: string;
  createdOn: string;
}

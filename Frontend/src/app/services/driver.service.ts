import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Driver, PasswordChangeRequest } from '../models/user.model';
import { RideCreationRequest, RideUpdateRequest, RideResponseDTO } from '../models/ride.model';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class DriverService {
  private apiUrl = 'http://localhost:8081/api/driver';

  constructor(private http: HttpClient, private authService: AuthService) { }

  createRide(rideRequest: RideCreationRequest): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.post(`${this.apiUrl}/rides?userEmail=${encodeURIComponent(userEmail)}`, rideRequest, { responseType: 'text' });
  }

  updateRideStatus(rideId: number, status: string): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.put(`${this.apiUrl}/rides/${rideId}/status?status=${status}&userEmail=${encodeURIComponent(userEmail)}`, {}, { responseType: 'text' });
  }

  updateRideDetails(rideId: number, rideRequest: RideUpdateRequest): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.put(`${this.apiUrl}/rides/${rideId}?userEmail=${encodeURIComponent(userEmail)}`, rideRequest, { responseType: 'text' });
  }

  requestRideCancellation(rideId: number): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.put(`${this.apiUrl}/rides/${rideId}/request-cancellation?userEmail=${encodeURIComponent(userEmail)}`, {}, { responseType: 'text' });
  }

  getAllActiveRides(sortBy?: string): Observable<RideResponseDTO[]> {
    const url = sortBy ? `${this.apiUrl}/rides/active?sortBy=${sortBy}` : `${this.apiUrl}/rides/active`;
    return this.http.get<RideResponseDTO[]>(url);
  }

  getMyRides(sortBy?: string): Observable<RideResponseDTO[]> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    const url = sortBy ? `${this.apiUrl}/rides/my-rides?userEmail=${encodeURIComponent(userEmail)}&sortBy=${sortBy}` : `${this.apiUrl}/rides/my-rides?userEmail=${encodeURIComponent(userEmail)}`;
    return this.http.get<RideResponseDTO[]>(url);
  }

  getAllMyRides(): Observable<RideResponseDTO[]> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.get<RideResponseDTO[]>(`${this.apiUrl}/rides/all-my-rides?userEmail=${encodeURIComponent(userEmail)}`);
  }



  updateDriverProfile(driverDTO: any): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.put(`${this.apiUrl}/profile?userEmail=${encodeURIComponent(userEmail)}`, driverDTO, { responseType: 'text' });
  }

  changePassword(passwordRequest: PasswordChangeRequest): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.put(`${this.apiUrl}/change-password?userEmail=${encodeURIComponent(userEmail)}`, passwordRequest, { responseType: 'text' });
  }

  getTotalRatings(): Observable<number> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.get<number>(`${this.apiUrl}/total-ratings?userEmail=${encodeURIComponent(userEmail)}`);
  }
}

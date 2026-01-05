import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PassengerRegistrationRequest, PassengerProfileUpdateRequest } from '../models/user.model';
import { RideResponseDTO, RatingRequest } from '../models/ride.model';
import { Booking } from '../models/ride.model';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class PassengerService {
  private apiUrl = 'http://localhost:8081/api/passenger';

  constructor(private http: HttpClient, private authService: AuthService) { }

  getAllActiveRides(sortBy?: string): Observable<RideResponseDTO[]> {
    const url = sortBy ? `${this.apiUrl}/rides/active?sortBy=${sortBy}` : `${this.apiUrl}/rides/active`;

    return this.http.get<RideResponseDTO[]>(url);
  }

  bookRide(rideId: number): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.post(`${this.apiUrl}/rides/${rideId}/book?userEmail=${encodeURIComponent(userEmail)}`, {}, { responseType: 'text' });
  }

  getPassengerBookings(): Observable<Booking[]> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    const url = `${this.apiUrl}/bookings?userEmail=${encodeURIComponent(userEmail)}`;

    return this.http.get<Booking[]>(url);
  }

  rateDriver(rideId: number, ratingRequest: RatingRequest): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.post(`${this.apiUrl}/rides/${rideId}/rate?userEmail=${encodeURIComponent(userEmail)}`, ratingRequest, { responseType: 'text' });
  }

  updatePassengerProfile(profileRequest: PassengerProfileUpdateRequest): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.put(`${this.apiUrl}/profile?userEmail=${encodeURIComponent(userEmail)}`, profileRequest, { responseType: 'text' });
  }

  deactivateAccount(): Observable<any> {
    const userEmail = this.authService.currentUserValue?.email;
    if (!userEmail) {
      throw new Error('User not logged in');
    }
    return this.http.put(`${this.apiUrl}/deactivate?userEmail=${encodeURIComponent(userEmail)}`, {}, { responseType: 'text' });
  }
}

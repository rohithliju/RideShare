import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Driver, Passenger, AuditLog } from '../models/user.model';
import { RideResponseDTO } from '../models/ride.model';

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private apiUrl = 'http://localhost:8081/api/admin';

  constructor(private http: HttpClient) { }

  getAllDrivers(sortBy?: string): Observable<Driver[]> {
    const url = sortBy ? `${this.apiUrl}/drivers?sortBy=${sortBy}` : `${this.apiUrl}/drivers`;
    return this.http.get<Driver[]>(url);
  }

  terminateDriver(driverId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/drivers/${driverId}/terminate`, {}, { responseType: 'text' });
  }

  createDriver(driverDTO: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/drivers`, driverDTO, { responseType: 'text' });
  }

  getAllPassengers(sortBy?: string): Observable<Passenger[]> {
    const url = sortBy ? `${this.apiUrl}/passengers?sortBy=${sortBy}` : `${this.apiUrl}/passengers`;
    return this.http.get<Passenger[]>(url);
  }

  getPendingRides(): Observable<RideResponseDTO[]> {
    return this.http.get<RideResponseDTO[]>(`${this.apiUrl}/rides/pending`);
  }

  getPendingUpdateRequests(): Observable<RideResponseDTO[]> {
    return this.http.get<RideResponseDTO[]>(`${this.apiUrl}/rides/pending-updates`);
  }

  getPendingCancellationRequests(): Observable<RideResponseDTO[]> {
    return this.http.get<RideResponseDTO[]>(`${this.apiUrl}/rides/pending-cancellations`);
  }

  getCancelledRides(): Observable<RideResponseDTO[]> {
    return this.http.get<RideResponseDTO[]>(`${this.apiUrl}/rides/cancelled`);
  }

  updateRideStatus(rideId: number, status: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/rides/${rideId}/status?status=${status}`, {});
  }

  approveRide(rideId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/rides/${rideId}/status?status=APPROVED`, {}, { responseType: 'text' });
  }

  rejectRide(rideId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/rides/${rideId}/status?status=REJECTED`, {}, { responseType: 'text' });
  }

  approveRideUpdate(rideId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/rides/${rideId}/approve-update`, {}, { responseType: 'text' });
  }

  rejectRideUpdate(rideId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/rides/${rideId}/reject-update`, {}, { responseType: 'text' });
  }

  approveCancellation(rideId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/rides/${rideId}/approve-cancellation`, {}, { responseType: 'text' });
  }

  rejectCancellation(rideId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/rides/${rideId}/reject-cancellation`, {}, { responseType: 'text' });
  }

  getAllAuditLogs(): Observable<AuditLog[]> {
    return this.http.get<AuditLog[]>(`${this.apiUrl}/audit-logs`);
  }
}

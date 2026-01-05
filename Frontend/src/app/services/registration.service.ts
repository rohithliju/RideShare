import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DriverRegistrationRequest, PassengerRegistrationRequest } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class RegistrationService {
  private apiUrl = 'http://localhost:8081/api/register';

  constructor(private http: HttpClient) { }

  registerDriver(request: DriverRegistrationRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/driver`, request, { responseType: 'text' });
  }

  registerPassenger(request: PassengerRegistrationRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/passenger`, request, { responseType: 'text' });
  }
}

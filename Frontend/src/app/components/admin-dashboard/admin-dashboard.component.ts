import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { AdminService } from '../../services/admin.service';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { User, Driver, Passenger, AuditLog } from '../../models/user.model';
import { RideResponseDTO } from '../../models/ride.model';

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  currentUser: User | null = null;
  drivers: Driver[] = [];
  passengers: Passenger[] = [];
  pendingRides: RideResponseDTO[] = [];
  pendingUpdateRequests: RideResponseDTO[] = [];
  pendingCancellationRequests: RideResponseDTO[] = [];
  auditLogs: AuditLog[] = [];
  displayedAuditLogs: AuditLog[] = [];
  loading = false;
  errorMessage = '';
  successMessage = '';
  
  
  showCreateDriverForm = false;
  creatingDriver = false;
  createDriverForm!: FormGroup;

  constructor(
    private authService: AuthService,
    private adminService: AdminService,
    private router: Router,
    private fb: FormBuilder
  ) {
    this.currentUser = this.authService.currentUserValue;
  }

  ngOnInit() {
    
    this.initCreateDriverForm();
    this.loadDashboardData();
  }

  loadDashboardData() {
    this.loading = true;
    this.errorMessage = '';

    
    forkJoin({
      drivers: this.adminService.getAllDrivers(),
      passengers: this.adminService.getAllPassengers(),
      pendingRides: this.adminService.getPendingRides(),
      pendingUpdateRequests: this.adminService.getPendingUpdateRequests(),
      pendingCancellationRequests: this.adminService.getPendingCancellationRequests(),
      auditLogs: this.adminService.getAllAuditLogs()
    }).subscribe({
      next: (data) => {
        this.drivers = data.drivers;
        this.passengers = data.passengers;
        this.pendingRides = data.pendingRides;
        this.pendingUpdateRequests = data.pendingUpdateRequests;
        this.pendingCancellationRequests = data.pendingCancellationRequests;
        this.auditLogs = data.auditLogs;
        this.displayedAuditLogs = this.auditLogs.slice(0, 10);
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load dashboard data';
        this.loading = false;
      }
    });
  }

  sortDrivers(sortBy: string): void {
    this.adminService.getAllDrivers(sortBy).subscribe({
      next: (drivers) => {
        this.drivers = drivers;
      },
      error: (error) => {
        this.errorMessage = 'Failed to sort drivers';
      }
    });
  }

  sortPassengers(sortBy: string): void {
    this.adminService.getAllPassengers(sortBy).subscribe({
      next: (passengers) => {
        this.passengers = passengers;
      },
      error: (error) => {
        this.errorMessage = 'Failed to sort passengers';
      }
    });
  }

  terminateDriver(driverId: number): void {
    if (confirm('Are you sure you want to terminate this driver?')) {
      this.adminService.terminateDriver(driverId).subscribe({
        next: (response) => {
          console.log('Driver terminated:', response);
          this.successMessage = 'Driver terminated successfully';
          this.loadDashboardData(); 
        },
        error: (error) => {
          console.error('Error terminating driver:', error);
          this.errorMessage = 'Failed to terminate driver';
        }
      });
    }
  }

  approveRide(rideId: number): void {
    if (confirm('Are you sure you want to approve this ride?')) {
      this.adminService.approveRide(rideId).subscribe({
        next: (response) => {
          console.log('Ride approved successfully:', response);
          console.log('Response type:', typeof response);
          console.log('Response details:', JSON.stringify(response));
          this.successMessage = 'Ride approved successfully';
          this.loadDashboardData(); 
        },
        error: (error) => {
          console.error('Error approving ride:', error);
          console.error('Error status:', error.status);
          console.error('Error statusText:', error.statusText);
          console.error('Error error:', error.error);
          console.error('Error message:', error.message);
          console.error('Full error object:', JSON.stringify(error));
          this.errorMessage = 'Failed to approve ride: ' + (error.error || error.message || 'Unknown error');
        }
      });
    }
  }

  rejectRide(rideId: number): void {
    if (confirm('Are you sure you want to reject this ride?')) {
      this.adminService.rejectRide(rideId).subscribe({
        next: (response) => {
          console.log('Ride rejected:', response);
          this.successMessage = 'Ride rejected successfully';
          this.loadDashboardData(); 
        },
        error: (error) => {
          console.error('Error rejecting ride:', error);
          this.errorMessage = 'Failed to reject ride';
        }
      });
    }
  }

  approveRideUpdate(rideId: number): void {
    if (confirm('Are you sure you want to approve this ride update?')) {
      this.adminService.approveRideUpdate(rideId).subscribe({
        next: (response) => {
          console.log('Ride update approved successfully:', response);
          this.successMessage = 'Ride update approved successfully';
          this.loadDashboardData(); 
        },
        error: (error) => {
          console.error('Error approving ride update:', error);
          console.error('Error details:', error.error);
          this.errorMessage = 'Failed to approve ride update: ' + (error.error || error.message || 'Unknown error');
        }
      });
    }
  }

  rejectRideUpdate(rideId: number): void {
    if (confirm('Are you sure you want to reject this ride update?')) {
      this.adminService.rejectRideUpdate(rideId).subscribe({
        next: (response) => {
          console.log('Ride update rejected:', response);
          this.successMessage = 'Ride update rejected successfully';
          this.loadDashboardData(); 
        },
        error: (error) => {
          console.error('Error rejecting ride update:', error);
          this.errorMessage = 'Failed to reject ride update';
        }
      });
    }
  }

  approveCancellation(rideId: number): void {
    if (confirm('Are you sure you want to approve this ride cancellation?')) {
      console.log('Approving cancellation for ride ID:', rideId);
      this.adminService.approveCancellation(rideId).subscribe({
        next: (response) => {
          console.log('Cancellation approved successfully:', response);
          console.log('Response type:', typeof response);
          console.log('Response details:', JSON.stringify(response));
          this.successMessage = 'Ride cancellation approved successfully';
          this.loadDashboardData(); 
        },
        error: (error) => {
          console.error('Error approving cancellation:', error);
          console.error('Error status:', error.status);
          console.error('Error statusText:', error.statusText);
          console.error('Error error:', error.error);
          console.error('Error message:', error.message);
          console.error('Full error object:', JSON.stringify(error));
          this.errorMessage = 'Failed to approve cancellation: ' + (error.error || error.message || 'Unknown error');
        }
      });
    }
  }

  rejectCancellation(rideId: number): void {
    if (confirm('Are you sure you want to reject this ride cancellation?')) {
      console.log('Rejecting cancellation for ride ID:', rideId);
      this.adminService.rejectCancellation(rideId).subscribe({
        next: (response) => {
          console.log('Cancellation rejected successfully:', response);
          console.log('Response type:', typeof response);
          console.log('Response details:', JSON.stringify(response));
          this.successMessage = 'Ride cancellation rejected successfully';
          this.loadDashboardData(); 
        },
        error: (error) => {
          console.error('Error rejecting cancellation:', error);
          console.error('Error status:', error.status);
          console.error('Error statusText:', error.statusText);
          console.error('Error error:', error.error);
          console.error('Error message:', error.message);
          console.error('Full error object:', JSON.stringify(error));
          this.errorMessage = 'Failed to reject cancellation: ' + (error.error || error.message || 'Unknown error');
        }
      });
    }
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  
  get totalPendingRequests(): number {
    return this.pendingRides.length + this.pendingUpdateRequests.length + this.pendingCancellationRequests.length;
  }

  get eligibleForTermination(): Driver[] {
    const eligible = this.drivers.filter(driver => 
      (driver.totalRides || 0) > 10 && 
      (driver.earnings || 0) > 5000 && 
      (driver.avgRating || 0) < 3.0
    );
    return eligible;
  }

  get eligibleForTerminationCount(): number {
    return this.eligibleForTermination.length;
  }

  get recentAuditLogs(): AuditLog[] {
    return this.auditLogs.slice(0, 10);
  }

  
  getRatingClass(rating: number): string {
    if (!rating) return 'no-rating';
    if (rating >= 4.5) return 'excellent';
    if (rating >= 4.0) return 'good';
    if (rating >= 3.0) return 'average';
    return 'poor';
  }

  showAllAuditLogs(): void {
    this.displayedAuditLogs = this.auditLogs;
  }

  showRecentAuditLogs(): void {
    this.displayedAuditLogs = this.auditLogs.slice(0, 10);
  }

  exportAuditLogsToCSV(): void {
    const logsToExport = this.displayedAuditLogs.length > 0 ? this.displayedAuditLogs : this.auditLogs;
    
    if (logsToExport.length === 0) {
      this.errorMessage = 'No audit logs to export';
      return;
    }

    
    const headers = ['Timestamp', 'Action', 'Entity', 'Details'];
    const csvContent = [
      headers.join(','),
      ...logsToExport.map(log => [
        `"${new Date(log.createdOn).toLocaleString()}"`,
        `"${log.action}"`,
        `"${log.entityType}"`,
        `"${log.description.replace(/"/g, '""')}"` 
      ].join(','))
    ].join('\n');

    
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    
    
    const isRecentOnly = this.displayedAuditLogs.length === 10 && this.displayedAuditLogs.length < this.auditLogs.length;
    const filename = isRecentOnly ? 
      `audit_logs_recent_${new Date().toISOString().split('T')[0]}.csv` : 
      `audit_logs_all_${new Date().toISOString().split('T')[0]}.csv`;
    
    link.setAttribute('download', filename);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    const exportType = isRecentOnly ? 'recent audit logs' : 'all audit logs';
    this.successMessage = `${logsToExport.length} ${exportType} exported successfully!`;
    setTimeout(() => {
      this.successMessage = '';
    }, 3000);
  }

  
  initCreateDriverForm(): void {
    this.createDriverForm = this.fb.group({
      driverName: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      mobile: ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
      licenseNumber: ['', [Validators.required, Validators.pattern(/^LI\d{7}$/)]],
      vehicleMake: ['', [Validators.required]],
      vehicleModel: ['', [Validators.required]],
      availableSeats: [4, [Validators.required, Validators.min(1), Validators.max(10)]]
    });
  }

  openCreateDriverForm(): void {
    this.showCreateDriverForm = true;
    this.createDriverForm.reset();
    this.createDriverForm.patchValue({ availableSeats: 4 });
  }

  cancelCreateDriver(): void {
    this.showCreateDriverForm = false;
    this.createDriverForm.reset();
  }

  createDriver(): void {
    if (this.createDriverForm.valid) {
      this.creatingDriver = true;
      this.errorMessage = '';
      
      const driverData = this.createDriverForm.value;
      console.log('Creating driver:', driverData);

      this.adminService.createDriver(driverData).subscribe({
        next: (response) => {
          console.log('Driver created successfully:', response);
          this.successMessage = 'Driver created successfully! Default password: Driver@123';
          this.showCreateDriverForm = false;
          this.createDriverForm.reset();
          this.creatingDriver = false;
          this.loadDashboardData(); 
        },
        error: (error) => {
          console.error('Error creating driver:', error);
          this.errorMessage = 'Failed to create driver: ' + (error.error || 'Unknown error');
          this.creatingDriver = false;
        }
      });
    }
  }
}

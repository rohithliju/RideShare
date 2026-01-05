import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { DriverService } from '../../services/driver.service';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { User } from '../../models/user.model';
import { RideResponseDTO, RideCreationRequest, RideUpdateRequest } from '../../models/ride.model';

@Component({
  selector: 'app-driver-dashboard',
  templateUrl: './driver-dashboard.component.html',
  styleUrls: ['./driver-dashboard.component.css']
})
export class DriverDashboardComponent implements OnInit {
  currentUser: User | null = null;
  myRides: RideResponseDTO[] = [];
  allMyRides: RideResponseDTO[] = []; // For completed rides count
  totalRatings: number = 0; // For displaying correct rating count
  loading = false;
  errorMessage = '';
  successMessage = '';

  // Forms
  createRideForm!: FormGroup;
  updateRideForm!: FormGroup;
  updateProfileForm!: FormGroup;
  changePasswordForm!: FormGroup;

  // UI States
  showCreateRideForm = false;
  showUpdateRideForm = false;
  showUpdateProfileForm = false;
  showChangePasswordForm = false;
  selectedRideForUpdate: RideResponseDTO | null = null;

  constructor(
    private authService: AuthService,
    private driverService: DriverService,
    private router: Router,
    private formBuilder: FormBuilder
  ) {
    this.currentUser = this.authService.currentUserValue;
    this.initializeForms();
  }

  ngOnInit() {
    if (!this.authService.isDriver()) {
      this.router.navigate(['/login']);
      return;
    }
    
    // Check if driver is inactive (using default password)
    if (this.currentUser?.status === 'INACTIVE') {
      this.successMessage = 'Welcome! Please change your default password to activate your account.';
    }
    
    this.loadDashboardData();
  }

  initializeForms() {
    this.createRideForm = this.formBuilder.group({
      source: ['', Validators.required],
      destination: ['', Validators.required],
      departureTime: ['', Validators.required],
      availableSeats: [1, [Validators.required, Validators.min(1), Validators.max(10)]],
      farePerSeat: [0, [Validators.required, Validators.min(0)]],
      distance: [0, [Validators.required, Validators.min(0)]]
    });

    this.updateRideForm = this.formBuilder.group({
      source: ['', Validators.required],
      destination: ['', Validators.required],
      departureTime: ['', Validators.required],
      availableSeats: [1, [Validators.required, Validators.min(1), Validators.max(10)]],
      farePerSeat: [0, [Validators.required, Validators.min(0)]],
      distance: [0, [Validators.required, Validators.min(0)]]
    });

    this.updateProfileForm = this.formBuilder.group({
      name: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      mobile: ['', Validators.required],
      vehicleMake: ['', Validators.required],
      vehicleModel: ['', Validators.required],
      availableSeats: [1, [Validators.required, Validators.min(1), Validators.max(10)]]
    });

    this.changePasswordForm = this.formBuilder.group({
      oldPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    });
  }

  loadDashboardData() {
    this.loading = true;
    this.errorMessage = '';

    this.driverService.getMyRides().subscribe({
      next: (rides) => {
        this.myRides = rides;
      },
      error: (error) => {
        console.error('Error loading my rides:', error);
        this.errorMessage = 'Failed to load rides: ' + (error.error || 'Unknown error');
        this.loading = false;
      }
    });

        // Load all driver's rides (including completed ones for stats)
    this.driverService.getAllMyRides().subscribe({
      next: (allRides) => {
        console.log('All my rides loaded:', allRides);
        this.allMyRides = allRides;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading all my rides:', error);
        // Don't set error message here as it's just for stats
        this.loading = false;
      }
    });

    // Load total ratings count
    this.driverService.getTotalRatings().subscribe({
      next: (totalRatings) => {
        console.log('Total ratings loaded:', totalRatings);
        this.totalRatings = totalRatings;
      },
      error: (error) => {
        console.error('Error loading total ratings:', error);
        this.totalRatings = 0; // Default to 0 if error
      }
    });
  }

  // Create Ride Functionality
  showCreateRide() {
    this.showCreateRideForm = true;
    this.showUpdateRideForm = false;
    this.showUpdateProfileForm = false;
    this.showChangePasswordForm = false;
  }

  createRide() {
    if (this.createRideForm.valid) {
      const rideRequest: RideCreationRequest = this.createRideForm.value;
      console.log('Creating ride:', rideRequest);

      this.driverService.createRide(rideRequest).subscribe({
        next: (response) => {
          console.log('Ride created:', response);
          this.successMessage = 'Ride created successfully! Waiting for admin approval.';
          this.showCreateRideForm = false;
          this.createRideForm.reset();
          this.loadDashboardData();
        },
        error: (error) => {
          console.error('Error creating ride:', error);
          if (error.status === 0) {
            this.errorMessage = 'Failed to connect to server. Please check if the backend is running.';
          } else if (error.error) {
            this.errorMessage = 'Failed to create ride: ' + error.error;
          } else {
            this.errorMessage = 'Failed to create ride. Please try again.';
          }
        }
      });
    }
  }

  // Update Ride Functionality
  showUpdateRide(ride: RideResponseDTO) {
    this.selectedRideForUpdate = ride;
    this.updateRideForm.patchValue({
      source: ride.source,
      destination: ride.destination,
      departureTime: ride.departureTime,
      availableSeats: ride.availableSeats,
      farePerSeat: ride.farePerSeat,
      distance: ride.distance
    });
    this.showUpdateRideForm = true;
    this.showCreateRideForm = false;
    this.showUpdateProfileForm = false;
    this.showChangePasswordForm = false;
  }

  updateRide() {
    if (this.updateRideForm.valid && this.selectedRideForUpdate) {
      const rideRequest: RideUpdateRequest = this.updateRideForm.value;
      console.log('Updating ride:', this.selectedRideForUpdate.id, rideRequest);

      this.driverService.updateRideDetails(this.selectedRideForUpdate.id, rideRequest).subscribe({
        next: (response) => {
          console.log('Ride update request sent successfully:', response);
          this.successMessage = 'Ride update requested successfully! Waiting for admin approval.';
          this.showUpdateRideForm = false;
          this.selectedRideForUpdate = null;
          this.loadDashboardData();
        },
        error: (error) => {
          console.error('Error updating ride:', error);
          if (error.status === 0) {
            this.errorMessage = 'Failed to connect to server. Please check if the backend is running.';
          } else if (error.error) {
            this.errorMessage = 'Failed to update ride: ' + error.error;
          } else {
            this.errorMessage = 'Failed to update ride. Please try again.';
          }
        }
      });
    }
  }

  // Update Ride Status
  updateRideStatus(rideId: number, status: string) {
    this.driverService.updateRideStatus(rideId, status).subscribe({
      next: (response) => {
        this.successMessage = 'Ride status updated successfully!';
        this.loadDashboardData();
      },
      error: (error) => {
        this.errorMessage = 'Failed to update ride status: ' + (error.error || 'Unknown error');
      }
    });
  }

  // Request Ride Cancellation
  requestRideCancellation(rideId: number) {
    if (confirm('Are you sure you want to request cancellation for this ride?')) {
      this.driverService.requestRideCancellation(rideId).subscribe({
        next: (response) => {
          this.successMessage = 'Ride cancellation requested successfully! Waiting for admin approval.';
          this.loadDashboardData();
        },
        error: (error) => {
          this.errorMessage = 'Failed to request ride cancellation: ' + (error.error || 'Unknown error');
        }
      });
    }
  }

  // Update Profile Functionality
  showUpdateProfile() {
    if (this.currentUser?.driver) {
      this.updateProfileForm.patchValue({
        name: this.currentUser.driver.driverName,
        email: this.currentUser.driver.email,
        mobile: this.currentUser.driver.mobile,
        vehicleMake: this.currentUser.driver.vehicleMake,
        vehicleModel: this.currentUser.driver.vehicleModel,
        availableSeats: this.currentUser.driver.availableSeats
      });
    }
    this.showUpdateProfileForm = true;
    this.showCreateRideForm = false;
    this.showUpdateRideForm = false;
    this.showChangePasswordForm = false;
  }

  updateProfile() {
    if (this.updateProfileForm.valid) {
      const formData = this.updateProfileForm.value;
      
      // Map frontend field names to backend DTO field names
      const profileData = {
        driverName: formData.name,
        email: formData.email,
        mobile: formData.mobile,
        vehicleMake: formData.vehicleMake,
        vehicleModel: formData.vehicleModel,
        availableSeats: formData.availableSeats
      };
      
      this.driverService.updateDriverProfile(profileData).subscribe({
        next: (response) => {
          this.successMessage = 'Profile updated successfully!';
          this.showUpdateProfileForm = false;
          if (this.currentUser?.driver) {
            this.currentUser.driver.driverName = formData.name;
            this.currentUser.driver.email = formData.email;
            this.currentUser.driver.mobile = formData.mobile;
            this.currentUser.driver.vehicleMake = formData.vehicleMake;
            this.currentUser.driver.vehicleModel = formData.vehicleModel;
            this.currentUser.driver.availableSeats = formData.availableSeats;
            localStorage.setItem('currentUser', JSON.stringify(this.currentUser));
          }
        },
        error: (error) => {
          this.errorMessage = 'Failed to update profile: ' + (error.error || 'Unknown error');
        }
      });
    }
  }

  // Change Password Functionality
  showChangePassword() {
    this.showChangePasswordForm = true;
    this.showCreateRideForm = false;
    this.showUpdateRideForm = false;
    this.showUpdateProfileForm = false;
  }

  changePassword() {
    if (this.changePasswordForm.valid) {
      const passwordData = this.changePasswordForm.value;
      
      if (passwordData.newPassword !== passwordData.confirmPassword) {
        this.errorMessage = 'New password and confirm password do not match!';
        return;
      }

      this.driverService.changePassword({
        oldPassword: passwordData.oldPassword,
        newPassword: passwordData.newPassword
      }).subscribe({
        next: (response) => {
          this.successMessage = 'Password changed successfully!';
          this.showChangePasswordForm = false;
          this.changePasswordForm.reset();
        },
        error: (error) => {
          this.errorMessage = 'Failed to change password: ' + (error.error || 'Unknown error');
        }
      });
    }
  }

  // Utility Methods
  cancelForm() {
    this.showCreateRideForm = false;
    this.showUpdateRideForm = false;
    this.showUpdateProfileForm = false;
    this.showChangePasswordForm = false;
    this.selectedRideForUpdate = null;
    this.errorMessage = '';
    this.successMessage = '';
  }

  sortRides(sortBy: string): void {
    this.driverService.getMyRides(sortBy).subscribe({
      next: (rides) => {
        this.myRides = rides;
      },
      error: (error) => {
        this.errorMessage = 'Failed to sort rides';
      }
    });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  get activeRidesCount(): number {
    return this.myRides.filter(ride => ride.rideStatus === 'IN_PROGRESS').length;
  }

  get completedRidesCount(): number {
    return this.allMyRides.filter(ride => ride.rideStatus === 'COMPLETED').length;
  }



  // Safe getters for driver data
  get driverName(): string {
    return this.currentUser?.driver?.driverName || 'N/A';
  }

  get driverId(): string {
    return this.currentUser?.driver?.driverId?.toString() || 'N/A';
  }

  get driverEmail(): string {
    return this.currentUser?.driver?.email || 'N/A';
  }

  get driverVehicle(): string {
    const make = this.currentUser?.driver?.vehicleMake || 'N/A';
    const model = this.currentUser?.driver?.vehicleModel || '';
    return model ? `${make} ${model}` : make;
  }

  get driverAvailableSeats(): string {
    return this.currentUser?.driver?.availableSeats?.toString() || 'N/A';
  }

  get driverEarnings(): string {
    return this.currentUser?.driver?.earnings?.toString() || '0';
  }

  get driverRating(): string {
    const rating = this.currentUser?.driver?.avgRating || 0;
    return rating.toFixed(2);
  }

  get driverTotalRides(): string {
    return this.currentUser?.driver?.totalRides?.toString() || '0';
  }



  get isDriverActive(): boolean {
    return this.currentUser?.status === 'ACTIVE';
  }
}

import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { PassengerService } from '../../services/passenger.service';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { User, PassengerProfileUpdateRequest } from '../../models/user.model';
import { RideResponseDTO, RatingRequest } from '../../models/ride.model';
import { Booking } from '../../models/ride.model';

@Component({
  selector: 'app-passenger-dashboard',
  templateUrl: './passenger-dashboard.component.html',
  styleUrls: ['./passenger-dashboard.component.css']
})
export class PassengerDashboardComponent implements OnInit {
  currentUser: User | null = null;
  availableRides: RideResponseDTO[] = [];
  myBookings: Booking[] = [];
  loading = false;
  errorMessage = '';
  successMessage = '';

  // Forms
  updateProfileForm!: FormGroup;
  ratingForm!: FormGroup;

  // UI States
  showUpdateProfileForm = false;
  showRatingForm = false;
  selectedRideForRating: RideResponseDTO | null = null;

  constructor(
    private authService: AuthService,
    private passengerService: PassengerService,
    private router: Router,
    private formBuilder: FormBuilder
  ) {
    this.currentUser = this.authService.currentUserValue;
    this.initializeForms();
  }

  ngOnInit() {
    if (!this.authService.isPassenger()) {
      this.router.navigate(['/login']);
      return;
    }
    this.loadDashboardData();
  }

  initializeForms() {
    this.updateProfileForm = this.formBuilder.group({
      name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      email: ['', [Validators.required, Validators.email]],
      mobile: ['', [Validators.required, Validators.pattern('^[0-9]{10}$')]],
      city: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]]
    });

    this.ratingForm = this.formBuilder.group({
      ratingValue: [5, [Validators.required, Validators.min(1), Validators.max(5)]]
    });
  }

  loadDashboardData() {
    this.loading = true;
    this.errorMessage = '';

    this.passengerService.getAllActiveRides().subscribe({
      next: (rides) => {
        this.availableRides = rides;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load rides: ' + (error.error || error.message);
      }
    });

    this.passengerService.getPassengerBookings().subscribe({
      next: (bookings) => {
        this.myBookings = bookings;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load bookings: ' + (error.error || error.message);
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  // Book Ride Functionality
  bookRide(rideId: number) {
    if (confirm('Are you sure you want to book this ride?')) {
      console.log('Booking ride:', rideId);
      this.passengerService.bookRide(rideId).subscribe({
        next: (response) => {
          console.log('Ride booked:', response);
          this.successMessage = 'Ride booked successfully!';
          this.loadDashboardData(); // Reload to update bookings
        },
        error: (error) => {
          console.error('Error booking ride:', error);
          this.errorMessage = 'Failed to book ride: ' + (error.error || 'Unknown error');
        }
      });
    }
  }

  // Rate Driver Functionality
  showRatingFormForRide(ride: RideResponseDTO) {
    this.selectedRideForRating = ride;
    this.ratingForm.patchValue({ ratingValue: 5 });
    this.showRatingForm = true;
    this.showUpdateProfileForm = false;
  }

  submitRating() {
    if (this.ratingForm.valid && this.selectedRideForRating) {
      const ratingRequest: RatingRequest = this.ratingForm.value;
      console.log('Submitting rating:', this.selectedRideForRating.id, ratingRequest);

      this.passengerService.rateDriver(this.selectedRideForRating.id, ratingRequest).subscribe({
        next: (response) => {
          console.log('Rating submitted:', response);
          this.successMessage = 'Driver rated successfully!';
          this.showRatingForm = false;
          this.selectedRideForRating = null;
        },
        error: (error) => {
          console.error('Error submitting rating:', error);
          // Display the specific error message from the backend
          const errorMessage = error.error || error.message || 'Unknown error';
          this.errorMessage = errorMessage;
          
          // If it's an "already rated" error, show it as a warning instead of error
          if (errorMessage.includes('already rated')) {
            this.successMessage = errorMessage;
            this.errorMessage = '';
            this.showRatingForm = false;
            this.selectedRideForRating = null;
          }
        }
      });
    }
  }

  // Update Profile Functionality
  showUpdateProfile() {
    if (this.currentUser?.passenger) {
      this.updateProfileForm.patchValue({
        name: this.currentUser.passenger.name,
        email: this.currentUser.passenger.email,
        mobile: this.currentUser.passenger.mobile?.toString() || '',
        city: this.currentUser.passenger.city
      });
    }
    this.showUpdateProfileForm = true;
    this.showRatingForm = false;
  }

  updateProfile() {
    if (this.updateProfileForm.valid) {
      const formValue = this.updateProfileForm.value;
      const profileData: PassengerProfileUpdateRequest = {
        ...formValue,
        mobile: parseInt(formValue.mobile, 10) // Convert string to number
      };
      console.log('Updating profile:', profileData);

      this.passengerService.updatePassengerProfile(profileData).subscribe({
        next: (response) => {
          console.log('Profile updated:', response);
          this.successMessage = 'Profile updated successfully!';
          this.showUpdateProfileForm = false;
          // Update current user data
          if (this.currentUser?.passenger) {
            Object.assign(this.currentUser.passenger, profileData);
            localStorage.setItem('currentUser', JSON.stringify(this.currentUser));
          }
        },
        error: (error) => {
          console.error('Error updating profile:', error);
          this.errorMessage = 'Failed to update profile: ' + (error.error || 'Unknown error');
        }
      });
    }
  }

  // Deactivate Account Functionality
  deactivateAccount() {
    if (confirm('Are you sure you want to deactivate your account? This action cannot be undone.')) {
      console.log('Deactivating account');
      this.passengerService.deactivateAccount().subscribe({
        next: (response) => {
          console.log('Account deactivated:', response);
          this.successMessage = 'Account deactivated successfully!';
          setTimeout(() => {
            this.authService.logout();
            this.router.navigate(['/login']);
          }, 2000);
        },
        error: (error) => {
          console.error('Error deactivating account:', error);
          this.errorMessage = 'Failed to deactivate account: ' + (error.error || 'Unknown error');
        }
      });
    }
  }

  // Utility Methods
  cancelForm() {
    this.showUpdateProfileForm = false;
    this.showRatingForm = false;
    this.selectedRideForRating = null;
    this.errorMessage = '';
    this.successMessage = '';
  }

  sortRides(sortBy: string): void {
    this.passengerService.getAllActiveRides(sortBy).subscribe({
      next: (rides) => {
        this.availableRides = rides;
      },
      error: (error) => {
        console.error('Error sorting rides:', error);
        this.errorMessage = 'Failed to sort rides';
      }
    });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  get completedBookingsCount(): number {
    return this.myBookings.filter(booking => 
      booking.status === 'CONFIRMED' && 
      booking.ride?.rideStatus === 'COMPLETED'
    ).length;
  }

  get activeBookingsCount(): number {
    return this.myBookings.filter(booking => booking.status === 'CONFIRMED').length;
  }

  get totalSpent(): string {
    const total = this.myBookings
      .filter(booking => booking.status === 'CONFIRMED')
      .reduce((sum, booking) => sum + ((booking.ride?.farePerSeat || 0) * booking.seatsBooked), 0);
    return total.toFixed(2);
  }

  // Safe getters for passenger data
  get passengerName(): string {
    return this.currentUser?.passenger?.name || 'N/A';
  }

  get passengerId(): string {
    return this.currentUser?.passenger?.passengerId?.toString() || 'N/A';
  }

  get isPassengerActive(): boolean {
    return this.currentUser?.passenger?.registrationStatus === 'ACTIVE';
  }

  getRatingClass(rating: number): string {
    if (rating >= 4.5) return 'rating-excellent';
    if (rating >= 4.0) return 'rating-good';
    if (rating >= 3.0) return 'rating-average';
    return 'rating-poor';
  }

  get passengerEmail(): string {
    return this.currentUser?.passenger?.email || 'N/A';
  }

  get passengerMobile(): string {
    return this.currentUser?.passenger?.mobile?.toString() || 'N/A';
  }

  get passengerCity(): string {
    return this.currentUser?.passenger?.city || 'N/A';
  }
}

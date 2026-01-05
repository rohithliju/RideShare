import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { RegistrationService } from '../../services/registration.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  registerForm!: FormGroup;
  userType: 'driver' | 'passenger' = 'passenger';
  loading = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private formBuilder: FormBuilder,
    private registrationService: RegistrationService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.route.params.subscribe(params => {
      this.userType = params['type'] as 'driver' | 'passenger';
      this.initializeForm();
    });
  }

  initializeForm() {
    if (this.userType === 'driver') {
      this.registerForm = this.formBuilder.group({
        driverName: ['', [Validators.required, Validators.minLength(2)]],
        email: ['', [Validators.required, Validators.email]],
        mobile: ['', [Validators.required, Validators.pattern('^[0-9]{10}$')]],
        licenseNumber: ['', [Validators.required, Validators.pattern('^LI[0-9]{7}$')]],
        vehicleMake: ['', Validators.required],
        vehicleModel: ['', Validators.required],
        availableSeats: ['', [Validators.required, Validators.min(1), Validators.max(8)]],
        password: ['', [Validators.required, Validators.minLength(6)]],
        confirmPassword: ['', Validators.required]
      }, { validators: this.passwordMatchValidator });
    } else {
      this.registerForm = this.formBuilder.group({
        name: ['', [Validators.required, Validators.minLength(2)]],
        email: ['', [Validators.required, Validators.email]],
        mobile: ['', [Validators.required, Validators.pattern('^[0-9]{10}$')]],
        city: ['', Validators.required],
        password: ['', [Validators.required, Validators.minLength(6)]],
        confirmPassword: ['', Validators.required]
      }, { validators: this.passwordMatchValidator });
    }
  }

  passwordMatchValidator(form: FormGroup) {
    const password = form.get('password');
    const confirmPassword = form.get('confirmPassword');
    
    if (password && confirmPassword && password.value !== confirmPassword.value) {
      confirmPassword.setErrors({ passwordMismatch: true });
      return { passwordMismatch: true };
    }
    
    return null;
  }

  onSubmit() {
    if (this.registerForm.valid) {
      this.loading = true;
      this.errorMessage = '';
      this.successMessage = '';

      const formData = this.registerForm.value;
      delete formData.confirmPassword;

             if (this.userType === 'driver') {
         this.registrationService.registerDriver(formData).subscribe({
                       next: (response) => {
              this.loading = false;
              this.successMessage = response;
              setTimeout(() => {
                this.router.navigate(['/login']);
              }, 2000);
            },
           error: (error) => {
             this.loading = false;
             if (typeof error === 'string') {
               this.errorMessage = error;
             } else if (error.error) {
               this.errorMessage = error.error;
             } else if (error.message) {
               this.errorMessage = error.message;
             } else {
               this.errorMessage = 'Registration failed. Please try again.';
             }
           }
         });
       } else {
         this.registrationService.registerPassenger(formData).subscribe({
                       next: (response) => {
              this.loading = false;
              this.successMessage = response;
              setTimeout(() => {
                this.router.navigate(['/login']);
              }, 2000);
            },
           error: (error) => {
             this.loading = false;
             if (typeof error === 'string') {
               this.errorMessage = error;
             } else if (error.error) {
               this.errorMessage = error.error;
             } else if (error.message) {
               this.errorMessage = error.message;
             } else {
               this.errorMessage = 'Registration failed. Please try again.';
             }
           }
         });
       }
    }
  }

  get f() {
    return this.registerForm.controls;
  }

  get isDriver(): boolean {
    return this.userType === 'driver';
  }
}

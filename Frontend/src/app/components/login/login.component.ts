import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  loginForm: FormGroup;
  loading = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.loginForm = this.formBuilder.group({
      username: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  onSubmit() {
    if (this.loginForm.valid) {
      this.loading = true;
      this.errorMessage = '';
      this.successMessage = '';

      const loginRequest = this.loginForm.value;
      
      this.authService.login(loginRequest).subscribe({
        next: (user) => {
          this.loading = false;
          this.successMessage = 'Login successful!';
          
          if (user.role === 'ADMIN') {
            this.router.navigate(['/admin/dashboard']);
          } else if (user.role === 'DRIVER') {
            this.router.navigate(['/driver/dashboard']);
          } else if (user.role === 'PASSENGER') {
            this.router.navigate(['/passenger/dashboard']);
          }
        },
        error: (error) => {
          this.loading = false;
          this.errorMessage = error.error || 'Login failed. Please check your credentials.';
        }
      });
    }
  }

  get f() {
    return this.loginForm.controls;
  }
}

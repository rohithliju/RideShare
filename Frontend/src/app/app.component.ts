import { Component } from '@angular/core';
import { AuthService } from './services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'RideShare - Carpooling Platform';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  get isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  get userRole(): string | null {
    return this.authService.getUserRole();
  }

  get userName(): string {
    const user = this.authService.currentUserValue;
    if (user?.role === 'DRIVER' && user.driver) {
      return user.driver.driverName;
    } else if (user?.role === 'PASSENGER' && user.passenger) {
      return user.passenger.name;
    } else if (user?.role === 'ADMIN') {
      return 'Admin';
    }
    return '';
  }

  logout() {
    if (confirm('Are you sure you want to logout?')) {
      this.authService.logout();
      this.router.navigate(['/login']);
    }
  }
}

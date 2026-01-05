import { Injectable } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  
  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/login']);
      return false;
    }

    const user = this.authService.currentUserValue;
    
 
    if (user?.role === 'DRIVER' && user.status === 'INACTIVE') {
      return true;
    }

    if (!this.authService.isActiveUser()) {
      this.router.navigate(['/login']);
      return false;
    }

    return true;
  }
}

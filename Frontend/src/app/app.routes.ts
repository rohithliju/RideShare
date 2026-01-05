import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { AdminDashboardComponent } from './components/admin-dashboard/admin-dashboard.component';
import { DriverDashboardComponent } from './components/driver-dashboard/driver-dashboard.component';
import { PassengerDashboardComponent } from './components/passenger-dashboard/passenger-dashboard.component';

import { AuthGuard } from './guards/auth.guard';
import { AdminGuard } from './guards/role.guard';
import { DriverGuard } from './guards/role.guard';
import { PassengerGuard } from './guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'register/:type', component: RegisterComponent },
  { 
    path: 'admin/dashboard', 
    component: AdminDashboardComponent,
    canActivate: [AuthGuard, AdminGuard]
  },
  { 
    path: 'driver/dashboard', 
    component: DriverDashboardComponent,
    canActivate: [AuthGuard, DriverGuard]
  },
  { 
    path: 'passenger/dashboard', 
    component: PassengerDashboardComponent,
    canActivate: [AuthGuard, PassengerGuard]
  },
  { path: '**', redirectTo: '/login' }
];

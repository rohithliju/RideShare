# RideShare Angular Frontend

A comprehensive Angular frontend application for the RideShare carpooling platform. This application provides role-based access for Admin, Driver, and Passenger users with full CRUD operations.

## Features

### Common Features (All Users)
- **US01**: Role-based login system
- **US20**: Secure logout with confirmation and cache clearing

### Admin Features
- **US02**: Create driver accounts with default passwords
- **US03**: View and manage registered drivers with sorting options
- **US04**: Terminate low-performance drivers
- **US05**: View registered passengers with ride statistics
- **US06**: Approve/reject ride requests from drivers
- **US07**: Audit trail management and CSV export

### Driver Features
- **US08**: Driver registration with license validation
- **US09**: Create rides with admin approval workflow
- **US10**: View all rides with sorting options
- **US11**: Edit ride details with approval workflow
- **US12**: Cancel rides with admin approval
- **US13**: Update driver profile information

### Passenger Features
- **US14**: Passenger registration with validation
- **US15**: Browse available active rides
- **US16**: Book rides and view booking history
- **US17**: Rate drivers after ride completion
- **US18**: Update passenger profile
- **US19**: Deactivate passenger account

## Prerequisites

- Node.js (version 16 or higher)
- npm (comes with Node.js)
- Angular CLI (`npm install -g @angular/cli`)
- Backend Spring Boot application running on `http://localhost:8081`

## Installation

1. **Clone or navigate to the project directory:**
   ```bash
   cd rideshare-frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Start the development server:**
   ```bash
   npm start
   ```

4. **Open your browser and navigate to:**
   ```
   http://localhost:4200
   ```

## Project Structure

```
src/
├── app/
│   ├── components/
│   │   ├── login/
│   │   │   ├── login.component.ts
│   │   │   ├── login.component.html
│   │   │   └── login.component.css
│   │   └── register/
│   │       ├── register.component.ts
│   │       ├── register.component.html
│   │       └── register.component.css
│   ├── models/
│   │   ├── user.model.ts
│   │   └── ride.model.ts
│   ├── services/
│   │   ├── auth.service.ts
│   │   ├── registration.service.ts
│   │   ├── admin.service.ts
│   │   ├── driver.service.ts
│   │   └── passenger.service.ts
│   ├── app.component.ts
│   ├── app.component.html
│   ├── app.component.css
│   └── app.module.ts
├── styles.css
└── main.ts
```

## API Configuration

The application is configured to communicate with the Spring Boot backend running on `http://localhost:8081`. Make sure your backend is running before using the frontend.

## Demo Credentials

### Admin Login
- **Email:** admin@rideshare.com
- **Password:** admin123

### Driver/Passenger Login
- Register new accounts through the registration forms
- Use the registered credentials to login

## Key Features

### Authentication & Authorization
- Role-based access control (Admin, Driver, Passenger)
- Session management with localStorage
- Automatic redirection based on user role
- Secure logout with cache clearing

### Form Validation
- Real-time form validation
- Custom validators for license numbers, mobile numbers, etc.
- Password confirmation validation
- Email format validation

### Responsive Design
- Mobile-friendly interface
- Material Design components
- Consistent styling across all pages

### Error Handling
- User-friendly error messages
- Loading states with spinners
- Success notifications
- Form validation feedback

## Development

### Adding New Components
1. Create component files in `src/app/components/`
2. Add component to `app.module.ts` declarations
3. Add routing if needed

### Adding New Services
1. Create service file in `src/app/services/`
2. Add service to `app.module.ts` providers (if needed)
3. Inject service in components

### Styling
- Global styles in `src/styles.css`
- Component-specific styles in component CSS files
- Material Design theme integration

## Build for Production

```bash
npm run build
```

The build artifacts will be stored in the `dist/` directory.

## Testing

```bash
npm test
```

## Troubleshooting

### Common Issues

1. **CORS Errors**: Ensure your backend has CORS configured for `http://localhost:4200`
2. **API Connection**: Verify backend is running on `http://localhost:8081`
3. **Dependencies**: Run `npm install` if you encounter module not found errors
4. **Port Conflicts**: Change port in `angular.json` if 4200 is occupied

### Backend Requirements

Make sure your Spring Boot backend includes:
- CORS configuration for frontend domain
- All required API endpoints as defined in the services
- Proper authentication and authorization
- Database setup with required tables

## Contributing

1. Follow Angular coding standards
2. Use TypeScript for type safety
3. Implement proper error handling
4. Add comments for complex logic
5. Test thoroughly before submitting

## License

This project is part of the RideShare carpooling platform.

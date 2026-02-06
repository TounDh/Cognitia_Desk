# User Management Module

## Overview

The User Management Module provides a comprehensive solution for user authentication, registration, and account management. It includes advanced security features such as two-factor authentication, password reset functionality, phone verification, and detailed user activity logging.

## Features

### Authentication
- **Secure Login System**: Email/username and password authentication
- **Session Management**: Persistent user sessions with "Remember Me" functionality
- **Role-Based Access Control**: Different user roles (Admin, Instructor, Student) with specific permissions

### Registration
- **Multi-Role Registration**: Separate registration flows for different user types
- **Email Verification**: Account verification through email links
- **Phone Verification**: SMS verification code for additional security
- **Form Validation**: Client and server-side validation of registration data

### Two-Factor Authentication (2FA)
- **Google Authenticator Integration**: Time-based one-time passwords (TOTP)
- **QR Code Generation**: Easy setup with QR code scanning
- **Backup Codes**: Recovery options for lost devices
- **Enforcement Policies**: Optional or mandatory 2FA based on user role

### Password Management
- **Secure Password Reset**: Email-based password reset functionality
- **Password Strength Validation**: Enforcing strong password policies
- **Password Hashing**: Secure storage using modern hashing algorithms

### User Profile Management
- **Profile Editing**: Users can update their personal information
- **Profile Picture Management**: Upload and manage profile pictures
- **Account Settings**: Manage notification preferences and security settings

### Security Features
- **Activity Logging**: Comprehensive logging of user actions
- **Login Attempt Tracking**: Protection against brute force attacks
- **IP Tracking**: Recording IP addresses for security monitoring
- **Device Tracking**: Monitoring of devices used for login

### Administrative Features
- **User Management Dashboard**: Admin interface for managing users
- **CSV Export**: Export user data and logs to CSV format
- **User Search and Filtering**: Find users based on various criteria
- **Bulk Actions**: Perform actions on multiple users simultaneously

## Technical Implementation

### Backend Technologies
- **Java/JavaFX**: Core application logic and UI
- **PHP/Symfony**: Web-based components
- **MySQL Database**: Data storage
- **RESTful API**: Communication between components

### Security Components
- **JWT Authentication**: Token-based authentication for API requests
- **CSRF Protection**: Prevention of cross-site request forgery attacks
- **XSS Prevention**: Sanitization of user inputs
- **Rate Limiting**: Protection against excessive requests

### External Services Integration
- **Twilio**: SMS verification and notifications
- **Google Authenticator**: 2FA implementation
- **SMTP Email Services**: Email notifications and verification

## Dependencies

### Java Dependencies
```xml
<!-- MySQL -->
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>

<!-- JavaFX -->
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>17.0.11</version>
</dependency>
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-fxml</artifactId>
    <version>17.0.11</version>
</dependency>

<!-- Jakarta Mail -->
<dependency>
    <groupId>com.sun.mail</groupId>
    <artifactId>jakarta.mail</artifactId>
    <version>2.0.1</version>
</dependency>

<!-- Twilio (SMS) -->
<dependency>
    <groupId>com.twilio.sdk</groupId>
    <artifactId>twilio</artifactId>
    <version>9.14.0</version>
</dependency>

<!-- Google Authenticator (2FA) -->
<dependency>
    <groupId>com.warrenstrange</groupId>
    <artifactId>googleauth</artifactId>
    <version>1.5.0</version>
</dependency>

<!-- ZXing (QR Code) -->
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>core</artifactId>
    <version>3.5.1</version>
</dependency>
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>javase</artifactId>
    <version>3.5.1</version>
</dependency>
```

### PHP/Symfony Dependencies
```json
"require": {
    "php": ">=8.1",
    "symfony/security-bundle": "6.4.*",
    "symfony/mailer": "6.4.*",
    "symfony/notifier": "6.4.*",
    "symfony/twilio-notifier": "6.4.*",
    "scheb/2fa-bundle": "*",
    "scheb/2fa-google-authenticator": "*",
    "scheb/2fa-email": "*",
    "endroid/qr-code": "^5.0",
    "symfonycasts/reset-password-bundle": "^1.13",
    "symfonycasts/verify-email-bundle": "^1.10",
    "twilio/sdk": "^8.3"
}
```

## Setup and Configuration

### Database Setup
1. Create the necessary database tables for user management
2. Configure database connection in `.env` file

### Email Configuration
1. Set up SMTP credentials in `.env` file
2. Configure email templates for verification and password reset

### SMS Configuration (Twilio)
1. Create a Twilio account and obtain API credentials
2. Configure Twilio credentials in the application

### Google Authenticator Setup
1. Configure the application name and issuer for Google Authenticator
2. Set up QR code generation parameters

## Usage Examples

### Registration Process
1. User fills out registration form
2. Email verification is sent
3. User verifies email
4. Phone verification (optional)
5. Account is activated

### Two-Factor Authentication Setup
1. User enables 2FA in account settings
2. QR code is generated for Google Authenticator
3. User scans QR code with Google Authenticator app
4. User verifies setup with a test code
5. 2FA is enabled for future logins

### Password Reset Flow
1. User requests password reset
2. Reset link is sent to user's email
3. User clicks link and enters new password
4. Password is updated and user is notified

### CSV Export
1. Admin selects data to export
2. System generates CSV file
3. File is downloaded to admin's device

## Security Best Practices

- Always use HTTPS for all communications
- Implement proper input validation and sanitization
- Use parameterized queries to prevent SQL injection
- Keep dependencies updated to patch security vulnerabilities
- Implement proper session management and timeout policies
- Use secure password hashing algorithms (bcrypt, Argon2)
- Implement rate limiting for login attempts
- Log security-relevant events for audit purposes

## Contributing

When contributing to the User Management Module:
1. Follow the existing code style and conventions
2. Write unit tests for new features
3. Document your changes thoroughly
4. Consider security implications of any changes

## License

This module is part of the main application and is covered by the application's license agreement.

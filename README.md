# Servora – Multi-Business Service Booking & Management Platform

Servora is a multi-business service booking and management platform designed to simplify how service-based businesses manage their daily operations and how customers access their services.

The platform allows multiple businesses to register, manage their services, organize staff, handle customer bookings, and track service progress through a centralized system.

Customers can explore available businesses, view their services, make appointments, and monitor their booking status.

## 🎯 Project Objectives

- Provide a centralized platform for managing multiple service-based businesses.
- Simplify service discovery and appointment booking.
- Enable businesses to manage their services, branches, and staff.
- Improve communication between customers and service providers.
- Provide real-time visibility into booking and service progress.
- Build a scalable and maintainable backend architecture.

## ✨ Core Features

### 1. Authentication & Authorization
- User registration and login.
- Role-based access control.
- Secure authentication and authorization.
- Password reset functionality.

### 2. Business Management
- Business registration and profile management.
- Multiple business branches.
- Business information and settings.
- Business-specific customer and booking management.

### 3. Service Management
- Create, update, and delete services.
- Manage service categories.
- Configure service descriptions and pricing.
- Manage service availability and duration.

### 4. Staff Management
- Register and manage staff members.
- Assign staff to services.
- Manage staff availability.
- Organize staff schedules.

### 5. Customer Management
- Customer profile management.
- View booking history.
- Manage customer information.
- Access business-specific service information.

### 6. Booking Management
- Browse available services.
- Create and manage appointments.
- Check service availability.
- View booking details and history.
- Cancel or reschedule bookings.

### 7. Service Tracking
- Track booking progress.
- Update service statuses.
- View service progress from the customer side.
- Maintain booking status history.

## 👥 User Roles

| Role | Responsibilities |
|---|---|
| Platform Admin | Manage and monitor the platform |
| Business Owner | Manage business operations |
| Business Staff | Handle assigned services and bookings |
| Customer | Discover services and manage bookings |

## 🏗️ System Architecture

Servora follows a layered backend architecture to maintain separation of concerns, maintainability, and scalability.

- Controller Layer – Handles incoming HTTP requests.
- Service Layer – Contains business logic.
- Repository Layer – Handles database operations.
- Entity Layer – Represents database entities.
- DTO Layer – Manages request and response data.
- Security Layer – Handles authentication and authorization.

## 🛠️ Technology Stack

### Backend
- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Hibernate

### Database
- PostgreSQL

### Development Tools
- IntelliJ IDEA
- Postman
- Git & GitHub
- Maven

## 📁 Project Structure

```text
servora/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/servora/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       ├── repository/
│   │   │       ├── security/
│   │   │       ├── service/
│   │   │       └── ServoraApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md
```

## 🔄 Main Business Workflow

1. A business owner registers on the platform.
2. The business owner configures business details and branches.
3. The business owner adds services and staff members.
4. Customers discover businesses and available services.
5. Customers submit booking requests.
6. Businesses manage and confirm booking requests.
7. Staff members handle assigned bookings.
8. Customers track the progress of their services.
9. Businesses complete the service and update the booking status.

## 🔐 Security Considerations

- Role-based authorization.
- Password hashing.
- Secure REST API endpoints.
- Input validation.
- Centralized exception handling.
- Business-level data access restrictions.

## 🚀 Future Improvements

- Online payment integration.
- Email and SMS notifications.
- Google Maps integration.
- Customer reviews and ratings.
- Advanced business analytics.
- Automated booking reminders.
- Real-time booking status notifications.

## 📌 Project Status

Currently under development.

## 👨‍💻 Author

**Saranga Samarakoon**

Software Engineering Undergraduate  
University of Sri Jayewardenepura, Sri Lanka

---

*Servora – One Platform. Every Service. Smarter Management.*

# Hospital Appointment Booking System

## Overview

The Hospital Appointment Booking System is a robust backend application built using Spring Boot and Java 17. It is designed to manage hospital operations efficiently, including appointment scheduling, user management, and department administration. The system features a fully secure architecture utilizing Spring Security and JWT (JSON Web Tokens) for authentication and role-based access control (RBAC).

## Features

- **Role-Based Access Control (RBAC)**: Distinct dashboards and permissions for Patients, Doctors, Nurses, and Administrators.
- **JWT Authentication**: Secure API endpoints with JSON Web Token-based stateless authentication.
- **Appointment Management**: Efficient scheduling, viewing, and management of medical appointments.
- **User Management**: Backend administrative support for registering and managing hospital staff and patients.
- **Department Administration**: Tools to manage hospital departments and organizational structures.
- **Responsive Dashboards**: Specialized frontend interfaces for different user roles (HTML/CSS/JS).

## Technology Stack

- **Java Version**: 17
- **Framework**: Spring Boot 3.2.5
- **Security**: Spring Security & JWT (`jjwt` 0.11.5)
- **Database**: MySQL with Spring Data JPA
- **Utilities**: Lombok for boilerplate code reduction
- **Testing**: JUnit, Mockito, and Spring Boot Test
- **Code Coverage**: JaCoCo Maven Plugin (minimum 70% line coverage enforced)
- **Frontend**: HTML, CSS, JavaScript (Vanilla/Bootstrap)

## Prerequisites

- Java Development Kit (JDK) 17 or higher
- Maven 3.6+
- MySQL Server 8.0+

## Setup and Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/sreya-s0/hospital-appointment-system.git
   cd hospital-appointment-system
   ```

2. **Configure the Database:**
   Update the `src/main/resources/application.properties` file with your MySQL database credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/hospital_db?createDatabaseIfNotExist=true
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```
   *(Note: Ensure you check the actual `application.properties` for the exact configuration structure used in this project.)*

3. **Build the project:**
   Use Maven to clean, compile, and package the application:
   ```bash
   mvn clean install
   ```

4. **Run the application:**
   You can run the application directly using the Maven plugin:
   ```bash
   mvn spring-boot:run
   ```
   The application will typically start on `http://localhost:8080`.

## Testing

The project includes a comprehensive test suite. To run the tests and generate a code coverage report, execute:
```bash
mvn test
```
The JaCoCo code coverage report will be generated at `target/site/jacoco/index.html`. The build will fail if the line coverage drops below 70% (excluding model, dto, config, and exception classes).

## API Endpoints

The system provides RESTful APIs secured via JWT. A typical authentication flow involves:
1. `POST /api/auth/login`: Authenticate and receive a JWT token.
2. Provide the token in the `Authorization` header (`Bearer <token>`) for subsequent requests to secured endpoints like `/api/appointments`, `/api/users`, etc.

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

# RRA Vehicle Tracking System

A Java Spring Boot application for the Rwanda Revenue Authority (RRA) to track vehicle ownership history.

## Project Overview

This system allows RRA to manage vehicle registrations, track ownership changes, and maintain historical records of vehicle transfers. The main features include:

- User management (signup/login) with JWT authentication
- Vehicle owner management
- Plate number management
- Vehicle registration
- Vehicle transfers between owners
- History of vehicle ownership

## Technology Stack

- Java 17
- Spring Boot 3.x
- Spring Security with JWT
- Spring Data JPA
- MySQL Database
- Swagger/OpenAPI for API documentation

## Getting Started

### Prerequisites

- Java 17 JDK
- Maven 3.6+
- MySQL 8.0+

### Database Setup

1. Create a MySQL database: `rra_vehicle_tracking`
2. Configure database credentials in `application.properties`

You can run the provided SQL script to set up the database:

```bash
mysql -u root -p < setup-database.sql
```

This will:
- Create the database if it doesn't exist
- Set the password for the root user to 'password'
- Grant necessary privileges

**Note:** If you want to use different database credentials, update both the `setup-database.sql` script and the `application.properties` file.

### Running the Application

1. Clone the repository
2. Navigate to the project root directory
3. Run `mvn clean install` to build the project
4. Run `mvn spring-boot:run` to start the application with MySQL
5. Access Swagger UI at: http://localhost:8080/swagger-ui.html

### Running with H2 Database (for testing)

If you don't want to set up MySQL, you can run the application with an in-memory H2 database:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Then you can access the H2 console at: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:testdb
- Username: sa
- Password: password

### Default Admin Account

The system is pre-configured with an admin user:
- Email: admin@rra.gov.rw
- Password: admin123
- National ID: 1234567890123456

## API Documentation

The API is documented using Swagger. Once the application is running, you can access the documentation at:
http://localhost:8080/swagger-ui.html

## Key Features

1. **User Management**
   - Users have names, email, phone, national ID, password, and roles
   - Signup and login functionality with JWT authentication

2. **Vehicle Owners and Plate Numbers**
   - Register car owners with their details
   - Search owners by National ID or phone number
   - Register plate numbers under specific owners
   - Display plate numbers associated with a given owner

3. **Vehicle Registration**
   - Register vehicles with their details (chassis number, manufacturer, etc.)
   - Associate vehicles with owners and plate numbers

4. **Vehicle Transfers**
   - Transfer vehicles between registered owners
   - Track purchase amounts during transfers
   - Manage plate number changes during transfers

5. **History Tracking**
   - Display the complete ownership history of any vehicle
   - Track who owned the vehicle, when, and for how much

## API Security

All APIs except for signup and login are protected and require a valid JWT token. 
The token should be included in the Authorization header using the Bearer schema.

## License

This project is licensed under the MIT License. 
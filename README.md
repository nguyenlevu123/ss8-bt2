# Flight Booking System - Spring Boot AOP Project

A comprehensive demonstration of **Aspect-Oriented Programming (AOP)** in Spring Boot for handling cross-cutting concerns in a flight booking system.

## 📋 Overview

This project implements a flight booking API with advanced AOP techniques to handle:
- **Data Sanitization** - Automatic input cleaning and normalization
- **Business Rule Enforcement** - Pre-execution validation
- **Failure Logging** - Audit trail for all errors

The system manages flights, bookings, and error tracking with a focus on clean separation of concerns.

## ✨ Key Features

### 1. Data Sanitization (@Around Aspect)
- Automatically trims whitespace from passenger names
- Converts names to uppercase
- Modifies method arguments before execution
- Demonstrates `ProceedingJoinPoint.proceed(args)` with parameter modification

**Example**:
```
Input:  "  john doe  "
Output: "JOHN DOE"
```

### 2. Business Rule Enforcement (@Before Aspect)
- Prevents ticket cancellation within 24 hours of departure
- Pre-execution validation before method runs
- Throws exceptions to block invalid operations

**Rule**: Cannot cancel tickets less than 24 hours before departure

### 3. Failure Logging (@AfterThrowing Aspect)
- Captures all exceptions from service layer
- Logs errors to MySQL database with:
  - Timestamp
  - Method name
  - Exception message
- Maintains audit trail for all failures

### 4. REST API Endpoints
```
POST /api/tickets/book
POST /api/tickets/cancel/{ticketId}
```

## 🚀 Quick Start

### Prerequisites
- JDK 21+
- MySQL 5.7+
- Gradle 8.0+

### 1. Setup Database
```bash
mysql -u root -p
CREATE DATABASE flight_booking;
EXIT;
```

### 2. Update Credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=yourPassword
```

### 3. Build & Run
```bash
./gradlew bootRun
```

Application starts at `http://localhost:8080`

### 4. Test the System
```bash
# Windows
test-api.bat

# Linux/macOS
bash test-api.sh
```

## 📁 Project Structure

```
src/main/java/com/example/ss8bt2/
├── Ss8Bt2Application.java          # Main application class
├── aspect/                          # AOP Aspects
│   ├── DataSanitizationAspect.java
│   ├── BusinessRuleEnforcementAspect.java
│   └── FailureLoggingAspect.java
├── config/
│   └── AopConfig.java               # AOP configuration
├── controller/
│   └── TicketController.java        # REST endpoints
├── dto/
│   ├── BookingRequest.java
│   └── BookingResponse.java
├── entity/                          # JPA Entities
│   ├── Flight.java
│   ├── Ticket.java
│   └── ErrorLog.java
├── exception/
│   └── BookingSystemException.java
├── repository/                      # Spring Data JPA
│   ├── FlightRepository.java
│   ├── TicketRepository.java
│   └── ErrorLogRepository.java
└── service/
    └── TicketService.java           # Business logic
```

## 📚 API Documentation

### Book a Ticket
```bash
POST /api/tickets/book
Content-Type: application/json

{
  "flightNumber": "VN123",
  "passengerName": "  john doe  "
}
```

**Response (Success)**:
```json
{
  "ticketId": 1,
  "message": "Ticket booked successfully",
  "passengerName": "JOHN DOE"
}
```

**Response (Error)**:
```
HTTP 400/500
"Error booking ticket: Flight not found: VN123"
```

### Cancel a Ticket
```bash
POST /api/tickets/cancel/{ticketId}

POST /api/tickets/cancel/1
```

**Response (Success)**:
```
"Ticket 1 canceled successfully"
```

**Response (Error)**:
```
HTTP 400
"Error canceling ticket: Cannot cancel ticket within 24 hours of departure"
```

## 🔍 AOP Concepts Explained

### @Around Aspect
- Intercepts method BEFORE and AFTER execution
- Can modify input parameters
- Can modify return value
- Must call `joinPoint.proceed()` to continue

```java
@Around("execution(* com.example.ss8bt2.service.TicketService.bookTicket(..))")
public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
    Object[] args = joinPoint.getArgs();
    args[1] = ((String) args[1]).trim().toUpperCase();
    return joinPoint.proceed(args);  // Proceed with modified args
}
```

### @Before Aspect
- Runs BEFORE method execution
- Cannot modify parameters
- Can throw exceptions to prevent execution

```java
@Before("execution(* com.example.ss8bt2.service.TicketService.cancelTicket(..))")
public void enforceNoCancellationWithin24Hours(JoinPoint joinPoint) {
    // Validation logic
}
```

### @AfterThrowing Aspect
- Runs ONLY when exception is thrown
- Has access to the exception
- Exception still propagates after aspect executes

```java
@AfterThrowing(pointcut = "execution(* com.example.ss8bt2.service.TicketService.*(..))", throwing = "ex")
public void logException(JoinPoint joinPoint, Throwable ex) {
    ErrorLog log = new ErrorLog(LocalDateTime.now(), joinPoint.getSignature().getName(), ex.getMessage());
    errorLogRepository.save(log);
}
```

## 🗄️ Database Schema

### Flights Table
```sql
CREATE TABLE flights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_number VARCHAR(50) UNIQUE NOT NULL,
    departure_time DATETIME NOT NULL,
    available_seats INT NOT NULL
);
```

### Tickets Table
```sql
CREATE TABLE tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    passenger_name VARCHAR(255) NOT NULL,
    flight_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (flight_id) REFERENCES flights(id)
);
```

### Error Logs Table
```sql
CREATE TABLE error_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    timestamp DATETIME NOT NULL,
    method_name VARCHAR(255) NOT NULL,
    exception_message LONGTEXT NOT NULL
);
```

## 🧪 Testing Examples

### Test 1: Data Sanitization
```bash
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN123", "passengerName": "  john doe  "}'
```

**Expected**: Passenger name stored as "JOHN DOE"

### Test 2: Empty Input Validation
```bash
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN123", "passengerName": ""}'
```

**Expected**: 400 Bad Request - "Passenger name cannot be empty"

### Test 3: Business Rule - Cancel Within 24 Hours
```bash
curl -X POST http://localhost:8080/api/tickets/cancel/1
```

**Expected**: Error if flight departs within 24 hours

### Test 4: Failure Logging
Check database after errors:
```sql
SELECT * FROM error_logs ORDER BY timestamp DESC;
```

## 📖 Documentation Files

- **[IMPLEMENTATION.md](IMPLEMENTATION.md)** - Detailed implementation guide with testing scenarios
- **[AOP-FLOW.md](AOP-FLOW.md)** - Comprehensive AOP flow diagrams and explanation
- **[SETUP.md](SETUP.md)** - Complete setup and build instructions
- **[database-setup.sql](database-setup.sql)** - Database schema and useful queries

## 🔧 Configuration

### application.properties
```properties
# Server
server.port=8080

# MySQL Database
spring.datasource.url=jdbc:mysql://localhost:3306/flight_booking?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# AOP
spring.aop.auto=true

# Logging
logging.level.com.example.ss8bt2=DEBUG
logging.level.org.springframework.aop=DEBUG
```

## 🛠️ Build & Run

### Build the Project
```bash
./gradlew clean build
```

### Run the Application
```bash
./gradlew bootRun
```

### Run with Custom Port
```bash
./gradlew bootRun --args='--server.port=8081'
```

## 📊 Sample Data

Application auto-creates sample flights on startup:

| Flight Number | Departure Time (from now) | Available Seats |
|---|---|---|
| VN123 | +48 hours | 100 |
| VN456 | +72 hours | 150 |
| VN789 | +6 hours | 50 |

## ⚠️ Common Issues & Solutions

### MySQL Connection Failed
- Ensure MySQL is running
- Check credentials in application.properties
- Verify database exists

### Port 8080 Already in Use
```bash
# Change port in application.properties
server.port=8081

# Or kill the process
lsof -ti:8080 | xargs kill -9  # Unix/Linux
```

### Aspects Not Applying
- Add `@EnableAspectJAutoProxy` to main class
- Ensure `@Aspect` and `@Component` on aspect classes
- Verify pointcut expressions match method names

### Build Fails
```bash
# Clean build
./gradlew clean build

# Clear cache
rm -rf ~/.gradle/caches
```

## 🎓 Learning Objectives

This project demonstrates:

1. ✅ AOP fundamentals in Spring Boot
2. ✅ @Around advice with parameter modification
3. ✅ @Before advice for pre-execution validation
4. ✅ @AfterThrowing advice for exception handling
5. ✅ Pointcut expressions and joinpoint manipulation
6. ✅ Cross-cutting concern separation
7. ✅ JPA/Hibernate entity mapping
8. ✅ Spring Data repositories
9. ✅ RESTful API design
10. ✅ Transaction management

## 📝 Key Code Snippets

### Parameter Modification in @Around
```java
@Around("execution(* com.example.ss8bt2.service.TicketService.bookTicket(..))")
public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
    Object[] args = joinPoint.getArgs();
    
    if (args.length >= 2 && args[1] != null) {
        String sanitizedName = ((String) args[1]).trim().toUpperCase();
        args[1] = sanitizedName;
    }
    
    return joinPoint.proceed(args);  // KEY: Pass modified args
}
```

### Exception Catching in @AfterThrowing
```java
@AfterThrowing(pointcut = "execution(* com.example.ss8bt2.service.TicketService.*(..))", throwing = "ex")
public void logException(JoinPoint joinPoint, Throwable ex) {
    String methodName = joinPoint.getSignature().getName();
    
    ErrorLog errorLog = new ErrorLog(
        LocalDateTime.now(),
        methodName,
        ex.getMessage()
    );
    
    errorLogRepository.save(errorLog);  // Log to database
}
```

### Business Rule Validation
```java
long hoursUntilDeparture = ChronoUnit.HOURS.between(
    LocalDateTime.now(),
    flight.getDepartureTime()
);

if (hoursUntilDeparture < 24) {
    throw new RuntimeException("Cannot cancel within 24 hours of departure");
}
```

## 🤝 Contributing

Feel free to extend this project with:
- Additional validation rules
- Email notifications on booking
- Payment processing
- User authentication
- Performance optimizations

## 📄 License

This project is for educational purposes.

## 👨‍🏫 Course Information

**Subject**: Spring Boot Advanced Programming
**Topic**: Aspect-Oriented Programming (AOP)
**Assignment**: Flight Booking System with AOP

---

**Created**: January 2024  
**Last Updated**: January 2024  
**Java Version**: 21  
**Spring Boot**: 4.0.6  
**MySQL**: 5.7+

---

For detailed documentation, see:
- [IMPLEMENTATION.md](IMPLEMENTATION.md) - Implementation details
- [AOP-FLOW.md](AOP-FLOW.md) - AOP execution flow
- [SETUP.md](SETUP.md) - Setup instructions

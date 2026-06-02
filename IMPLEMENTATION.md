# Flight Booking System - Implementation Guide

## System Architecture

This is a Spring Boot application implementing a Flight Booking System with AOP (Aspect-Oriented Programming) for cross-cutting concerns.

### Project Structure

```
src/main/java/com/example/ss8bt2/
├── Ss8Bt2Application.java         # Main application class
├── aspect/
│   ├── DataSanitizationAspect.java         # @Around - sanitizes passenger names
│   ├── BusinessRuleEnforcementAspect.java  # @Before - enforces 24-hour rule
│   └── FailureLoggingAspect.java           # @AfterThrowing - logs errors
├── config/
│   └── AopConfig.java                      # AOP configuration
├── controller/
│   └── TicketController.java               # REST endpoints
├── dto/
│   ├── BookingRequest.java                 # Request DTO
│   └── BookingResponse.java                # Response DTO
├── entity/
│   ├── Flight.java                         # Flight entity
│   ├── Ticket.java                         # Ticket entity
│   └── ErrorLog.java                       # Error log entity
├── repository/
│   ├── FlightRepository.java              # Flight repository
│   ├── TicketRepository.java              # Ticket repository
│   └── ErrorLogRepository.java            # Error log repository
└── service/
    └── TicketService.java                  # Business logic layer
```

## Key Features Implemented

### 1. **Data Sanitization (@Around Aspect)**
- **File**: [src/main/java/com/example/ss8bt2/aspect/DataSanitizationAspect.java](src/main/java/com/example/ss8bt2/aspect/DataSanitizationAspect.java)
- **What it does**:
  - Intercepts `bookTicket()` method calls
  - Extracts `passengerName` parameter from method arguments
  - Trims whitespace: " john doe " → "john doe"
  - Converts to uppercase: "john doe" → "JOHN DOE"
  - Replaces the original parameter in args array
  - Calls `joinPoint.proceed(args)` with sanitized arguments

### 2. **Business Rule Enforcement (@Before Aspect)**
- **File**: [src/main/java/com/example/ss8bt2/aspect/BusinessRuleEnforcementAspect.java](src/main/java/com/example/ss8bt2/aspect/BusinessRuleEnforcementAspect.java)
- **What it does**:
  - Runs BEFORE `cancelTicket()` method execution
  - Logs the cancellation request
  - The actual business logic (24-hour check) is in the service layer
  - If < 24 hours before departure, throws `RuntimeException`

### 3. **Failure Logging (@AfterThrowing Aspect)**
- **File**: [src/main/java/com/example/ss8bt2/aspect/FailureLoggingAspect.java](src/main/java/com/example/ss8bt2/aspect/FailureLoggingAspect.java)
- **What it does**:
  - Catches ALL exceptions thrown by TicketService methods
  - Extracts method name and exception message
  - Creates an ErrorLog entity with:
    - `timestamp`: Current time
    - `methodName`: Name of the method that threw exception
    - `exceptionMessage`: Exception message
  - Saves to database via `errorLogRepository.save()`
  - Allows exception to propagate

## Database Configuration

### MySQL Setup

```bash
# Create database
CREATE DATABASE flight_booking;
USE flight_booking;
```

**application.properties** configuration:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/flight_booking?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
```

### Database Tables

Tables are automatically created by Hibernate with `ddl-auto=update`:

- **flights**: id, flightNumber, departureTime, availableSeats
- **tickets**: id, passengerName, flightId, status
- **error_logs**: id, timestamp, methodName, exceptionMessage

## REST API Endpoints

### 1. Book a Ticket
```
POST /api/tickets/book
Content-Type: application/json

Request Body:
{
  "flightNumber": "VN123",
  "passengerName": " john doe "
}

Response (Success):
{
  "ticketId": 1,
  "message": "Ticket booked successfully",
  "passengerName": "JOHN DOE"
}

Response (Error):
"Error booking ticket: No available seats for flight: VN123"
```

### 2. Cancel a Ticket
```
POST /api/tickets/cancel/{ticketId}

Example: POST /api/tickets/cancel/1

Response (Success):
"Ticket 1 canceled successfully"

Response (Error):
"Error canceling ticket: Cannot cancel ticket within 24 hours of departure. Hours remaining: 6"
```

## Testing the System

### Prerequisite
1. Start MySQL server
2. Build and run the Spring Boot application
3. Application will automatically create sample flights on startup

### Test Scenarios

#### Test 1: Data Sanitization
```bash
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "VN123",
    "passengerName": "  nguyen van a  "
  }'
```

**Expected Output**:
- Console shows: "Sanitized passenger name: 'NGUYEN VAN A'"
- Response contains: "passengerName": "NGUYEN VAN A"

#### Test 2: Empty Passenger Name (Controller Validation)
```bash
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "VN123",
    "passengerName": ""
  }'
```

**Expected Output**:
- Returns 400 Bad Request
- Message: "Passenger name cannot be empty or null"

#### Test 3: Flight Not Found (Failure Logging)
```bash
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "INVALID",
    "passengerName": "John Doe"
  }'
```

**Expected Output**:
- Error response: "Error booking ticket: Flight not found: INVALID"
- ErrorLog entry created in database with error details

#### Test 4: Cancel within 24 hours (Business Rule)
```bash
# First, book a ticket on flight VN789 (departs in 6 hours)
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "VN789",
    "passengerName": "Test Passenger"
  }'

# Then try to cancel it (should fail)
curl -X POST http://localhost:8080/api/tickets/cancel/1
```

**Expected Output**:
- Error: "Cannot cancel ticket within 24 hours of departure"
- ErrorLog entry created in database

#### Test 5: Cancel after 24 hours (Success)
```bash
# Book ticket on flight VN123 (departs in 48 hours)
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "VN123",
    "passengerName": "John Doe"
  }'

# Cancel it (should succeed)
curl -X POST http://localhost:8080/api/tickets/cancel/2
```

**Expected Output**:
- Success: "Ticket 2 canceled successfully"
- No ErrorLog entry created

## Key Implementation Details

### AOP Concepts Demonstrated

1. **@Around Advice**
   - Intercepts method call
   - Modifies input parameters (Object[] args)
   - Calls `joinPoint.proceed(args)` with modified arguments
   - Can also modify return value

2. **@Before Advice**
   - Runs before method execution
   - Cannot modify method arguments
   - Can throw exceptions to prevent execution

3. **@AfterThrowing Advice**
   - Runs when method throws exception
   - Has access to exception object
   - Exception still propagates after aspect execution

### Parameter Modification in @Around
```java
// Get original parameters
Object[] args = joinPoint.getArgs();

// Modify the parameter (args[1] is passengerName)
args[1] = sanitizedName;

// Proceed with modified arguments
return joinPoint.proceed(args);
```

### Exception Handling Flow
```
TicketService.bookTicket()
    ↓
DataSanitizationAspect (@Around) - Sanitizes input
    ↓
BusinessRuleEnforcementAspect (@Before) - Checks rules
    ↓
Service Logic - Executes business logic
    ↓
Exception thrown
    ↓
FailureLoggingAspect (@AfterThrowing) - Logs error
    ↓
Exception propagates to Controller
```

## Running the Application

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# The application starts on http://localhost:8080
```

## Monitoring and Debugging

### Console Output Examples

#### Successful Booking:
```
Data Sanitization Aspect:
  Original passenger name: ' john doe '
  Sanitized passenger name: 'JOHN DOE'
```

#### Failure Logging:
```
Failure Logging Aspect:
  Method: bookTicket
  Exception: No available seats for flight: VN123
  Error logged to database successfully
```

### Check Errors in Database
```sql
SELECT * FROM error_logs ORDER BY timestamp DESC;
```

## Troubleshooting

### Issue: Aspect not executing
- Verify `@EnableAspectJAutoProxy` is present in main class
- Ensure aspects are in the component-scan path
- Check that aspect classes have `@Aspect` and `@Component` annotations

### Issue: Parameter modification not working
- Must modify `Object[]` array before calling `joinPoint.proceed(args)`
- Pass the modified array to `proceed()` method

### Issue: Database connection failed
- Verify MySQL is running on localhost:3306
- Check database credentials in application.properties
- Ensure database is created or `createDatabaseIfNotExist=true`

## Notes

- All timestamps are stored in UTC (MySQL serverTimezone=UTC)
- Passenger names are stored in uppercase after sanitization
- Tickets can only be booked if available seats > 0
- Canceled tickets cannot be re-booked
- Error logs provide audit trail for all failures

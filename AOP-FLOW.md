# AOP Flow Documentation

## System Overview

The Flight Booking System uses **Aspect-Oriented Programming (AOP)** to handle cross-cutting concerns:
- **Data Sanitization**: Input parameter processing
- **Business Rule Enforcement**: Pre-execution validation
- **Failure Logging**: Exception handling and audit trail

---

## 1. Data Sanitization Aspect (@Around)

### Location
`src/main/java/com/example/ss8bt2/aspect/DataSanitizationAspect.java`

### Purpose
Transform raw user input into consistent, safe data format before business logic execution.

### How It Works

```
User Input (Request)
    ↓
Controller Validation (null/empty check)
    ↓
@Around Aspect triggers on bookTicket()
    ↓
Extract parameters: Object[] args = joinPoint.getArgs()
    ↓
args[0] = flightNumber (unchanged)
args[1] = passengerName (SANITIZE THIS)
    ↓
Transform:
  - Original: "  john doe  " (with spaces)
  - After trim(): "john doe"
  - After toUpperCase(): "JOHN DOE"
    ↓
Replace parameter: args[1] = "JOHN DOE"
    ↓
Proceed with modified args: joinPoint.proceed(args)
    ↓
Service receives sanitized input
```

### Code Example
```java
@Around("execution(* com.example.ss8bt2.service.TicketService.bookTicket(..))")
public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
    Object[] args = joinPoint.getArgs();
    
    if (args.length >= 2 && args[1] != null) {
        String originalName = (String) args[1];
        String sanitizedName = originalName.trim().toUpperCase();
        
        // KEY: Modify the arguments array
        args[1] = sanitizedName;
    }
    
    // KEY: Proceed with modified arguments
    return joinPoint.proceed(args);
}
```

### Testing Data Sanitization
```bash
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN123", "passengerName": "  john doe  "}'
```

**Console Output**:
```
Data Sanitization Aspect:
  Original passenger name: '  john doe  '
  Sanitized passenger name: 'JOHN DOE'
```

**Database Result**: Passenger stored as "JOHN DOE"

---

## 2. Business Rule Enforcement Aspect (@Before)

### Location
`src/main/java/com/example/ss8bt2/aspect/BusinessRuleEnforcementAspect.java`

### Purpose
Validate business rules BEFORE method execution. Prevent invalid operations.

### Rule
**Cannot cancel tickets within 24 hours of departure**

### How It Works

```
Cancel Request (ticketId = 1)
    ↓
@Before Aspect triggers on cancelTicket()
    ↓
Extract ticketId from parameters
    ↓
Log the cancellation attempt
    ↓
Proceed to Service layer
    ↓
Service checks: NOW - departureTime < 24 hours?
    ↓
YES → Throw RuntimeException ✗
NO  → Continue with cancellation ✓
```

### Flow with Time Check

```
Flight Departure: 2024-01-15 14:00:00 UTC
Current Time:     2024-01-15 04:00:00 UTC
Time Remaining:   10 hours

Check: 10 hours < 24 hours? → YES
Result: Cannot cancel (RuntimeException thrown)
```

### Code Example
```java
@Before("execution(* com.example.ss8bt2.service.TicketService.cancelTicket(..))")
public void enforceNoCancellationWithin24Hours(JoinPoint joinPoint) {
    Long ticketId = (Long) joinPoint.getArgs()[0];
    System.out.println("Checking cancellation rule for ticket: " + ticketId);
    // Actual logic in service layer
}
```

### Service Layer Implementation
```java
long hoursUntilDeparture = ChronoUnit.HOURS.between(
    LocalDateTime.now(),
    flight.getDepartureTime()
);

if (hoursUntilDeparture < 24) {
    throw new RuntimeException(
        "Cannot cancel within 24 hours. Hours remaining: " + hoursUntilDeparture
    );
}
```

### Testing Business Rule
```bash
# Book on flight departing in 6 hours
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN789", "passengerName": "Test"}'

# Try to cancel (should fail)
curl -X POST http://localhost:8080/api/tickets/cancel/1
```

**Response**: `Error canceling ticket: Cannot cancel within 24 hours`

---

## 3. Failure Logging Aspect (@AfterThrowing)

### Location
`src/main/java/com/example/ss8bt2/aspect/FailureLoggingAspect.java`

### Purpose
Catch exceptions, create audit log entries, and allow exceptions to propagate.

### How It Works

```
Service Method Execution
    ↓
Exception Thrown (RuntimeException, etc.)
    ↓
@AfterThrowing Aspect catches exception
    ↓
Extract information:
  - methodName: "bookTicket"
  - exceptionMessage: "Flight not found"
    ↓
Create ErrorLog entity:
  {
    timestamp: NOW(),
    methodName: "bookTicket",
    exceptionMessage: "Flight not found: VN999"
  }
    ↓
Save to database via errorLogRepository.save()
    ↓
Exception still propagates to caller
    ↓
Controller receives exception
    ↓
Controller sends error response to client
```

### Code Example
```java
@AfterThrowing(
    pointcut = "execution(* com.example.ss8bt2.service.TicketService.*(..))",
    throwing = "ex"
)
public void logException(JoinPoint joinPoint, Throwable ex) {
    String methodName = joinPoint.getSignature().getName();
    String exceptionMessage = ex.getMessage();
    
    // Create and save error log
    ErrorLog errorLog = new ErrorLog(
        LocalDateTime.now(),
        methodName,
        exceptionMessage
    );
    
    errorLogRepository.save(errorLog);
}
```

### Testing Failure Logging
```bash
# Try to book with invalid flight
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "INVALID", "passengerName": "John"}'
```

**Console Output**:
```
Failure Logging Aspect:
  Method: bookTicket
  Exception: Flight not found: INVALID
  Error logged to database successfully
```

**Database Entry**:
```
error_logs:
  id: 1
  timestamp: 2024-01-15 12:34:56
  methodName: bookTicket
  exceptionMessage: Flight not found: INVALID
```

---

## Complete Execution Flow

### Scenario: User books a ticket

```
1. HTTP Request arrives
   POST /api/tickets/book
   Body: { "flightNumber": "VN123", "passengerName": "  john doe  " }

2. Controller processes request
   ✓ Validates passenger name not empty
   ✓ Validates flight number not empty
   ✓ Calls service.bookTicket(flightNumber, passengerName)

3. DataSanitizationAspect @Around
   ✓ Intercepts bookTicket() call
   ✓ Transforms: "  john doe  " → "JOHN DOE"
   ✓ Modifies args[1]
   ✓ Calls joinPoint.proceed(args)

4. BusinessRuleEnforcementAspect @Before
   ✓ Logs ticket booking attempt
   ✓ Allows method to proceed

5. TicketService.bookTicket() executes
   ✓ Finds flight VN123
   ✓ Checks available seats > 0
   ✓ Creates Ticket with sanitized name
   ✓ Saves to database
   ✓ Returns created ticket

6. Response sent to client
   {
     "ticketId": 1,
     "message": "Ticket booked successfully",
     "passengerName": "JOHN DOE"
   }
```

### Scenario: Exception occurs (e.g., Flight not found)

```
1. HTTP Request arrives
   POST /api/tickets/book
   Body: { "flightNumber": "INVALID", "passengerName": "John" }

2. Controller processes request
   ✓ Validates input
   ✓ Calls service.bookTicket("INVALID", "John")

3. DataSanitizationAspect @Around
   ✓ Transforms: "John" → "JOHN"
   ✓ Calls joinPoint.proceed(args)

4. TicketService.bookTicket() executes
   ✗ Throws RuntimeException: "Flight not found: INVALID"

5. FailureLoggingAspect @AfterThrowing
   ✓ Catches the RuntimeException
   ✓ Creates ErrorLog with:
       - timestamp: 2024-01-15 12:34:56
       - methodName: "bookTicket"
       - exceptionMessage: "Flight not found: INVALID"
   ✓ Saves to error_logs table
   ✓ Allows exception to propagate

6. Controller catches exception
   ✓ Sends error response
   
7. Response sent to client
   HTTP 500
   "Error booking ticket: Flight not found: INVALID"

8. Database audit trail created
   error_logs table now has entry with failure details
```

---

## AOP Pointcuts Explained

### 1. BookTicket Pointcut
```java
@Around("execution(* com.example.ss8bt2.service.TicketService.bookTicket(..))")
```
- **Method**: bookTicket (takes flightNumber and passengerName)
- **Aspect Type**: @Around (before AND after execution)
- **Why**: Can modify input parameters before method runs

### 2. CancelTicket Pointcut
```java
@Before("execution(* com.example.ss8bt2.service.TicketService.cancelTicket(..))")
```
- **Method**: cancelTicket (takes ticketId)
- **Aspect Type**: @Before (only before execution)
- **Why**: Can throw exception to prevent execution

### 3. All Service Methods Pointcut (Error Logging)
```java
@AfterThrowing(
    pointcut = "execution(* com.example.ss8bt2.service.TicketService.*(..))",
    throwing = "ex"
)
```
- **Methods**: ALL public methods in TicketService
- **Aspect Type**: @AfterThrowing (only if exception occurs)
- **Why**: Catches all errors for audit logging

---

## Key Takeaways

| Aspect | Type | Timing | Purpose | Can Modify Input? | Can Prevent Execution? |
|--------|------|--------|---------|-------------------|----------------------|
| Data Sanitization | @Around | Before & After | Transform input | ✓ YES | ✗ NO |
| Business Rule | @Before | Before Only | Validate rules | ✗ NO | ✓ YES |
| Failure Logging | @AfterThrowing | When Exception | Audit trail | ✗ NO | ✗ NO |

---

## Debugging AOP

### Enable AOP Debug Logging
In `application.properties`:
```properties
logging.level.org.springframework.aop=DEBUG
logging.level.com.example.ss8bt2.aspect=DEBUG
```

### Check if Aspects are Applied
```bash
# Look for these patterns in logs when starting application
"Beans with Aspect annotations" 
"Aspect instances created"
"Pointcut: execution(...)"
```

### Verify Parameter Modification
Add this in DataSanitizationAspect:
```java
System.out.println("BEFORE: " + Arrays.toString(args));
// ... modify args ...
System.out.println("AFTER: " + Arrays.toString(args));
```

---

## Performance Considerations

1. **Aspect Overhead**: Each method call has small overhead
   - @Around: Slight overhead due to parameter modification
   - @Before: Minimal overhead
   - @AfterThrowing: No overhead for successful executions

2. **Database Logging**: Error logging writes to database
   - Consider async processing for high-volume errors
   - Use database batch operations if many errors

3. **Best Practices**:
   - Keep aspect logic lightweight
   - Use specific pointcuts (not too broad)
   - Consider caching for repeated checks

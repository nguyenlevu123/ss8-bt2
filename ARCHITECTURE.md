# System Architecture & Flow Diagrams

## System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        HTTP Client/Browser                       │
└──────────────────────────────┬──────────────────────────────────┘
                               │
                    HTTP POST Request
                               │
        ┌──────────────────────▼───────────────────────┐
        │      TicketController                        │
        │  • Input Validation (null/empty check)       │
        │  • Request/Response handling                 │
        └──────────────────────┬───────────────────────┘
                               │
    ┌──────────────────────────▼────────────────────────────┐
    │                    AOP Aspects                        │
    │  ┌────────────────────────────────────────────────┐   │
    │  │ 1. DataSanitizationAspect (@Around)           │   │
    │  │    - Trim whitespace                          │   │
    │  │    - Convert to uppercase                     │   │
    │  │    - Modify parameters                        │   │
    │  └────────────────────────────────────────────────┘   │
    │  ┌────────────────────────────────────────────────┐   │
    │  │ 2. BusinessRuleEnforcementAspect (@Before)    │   │
    │  │    - Validate 24-hour cancellation rule       │   │
    │  │    - Throw exception if violated              │   │
    │  └────────────────────────────────────────────────┘   │
    │  ┌────────────────────────────────────────────────┐   │
    │  │ 3. FailureLoggingAspect (@AfterThrowing)      │   │
    │  │    - Catch exceptions                         │   │
    │  │    - Log to ErrorLog table                    │   │
    │  │    - Allow exception to propagate             │   │
    │  └────────────────────────────────────────────────┘   │
    └──────────────────────┬───────────────────────────────┘
                           │
        ┌──────────────────▼──────────────────┐
        │      TicketService                   │
        │  • bookTicket()                      │
        │  • cancelTicket()                    │
        │  • Business Logic Implementation    │
        └──────────────────┬──────────────────┘
                           │
    ┌──────────────────────▼──────────────────────────┐
    │      Repository Layer (Spring Data JPA)        │
    │  • FlightRepository                            │
    │  • TicketRepository                            │
    │  • ErrorLogRepository                          │
    └──────────────────────┬──────────────────────────┘
                           │
                ┌──────────▼──────────┐
                │   MySQL Database    │
                │  ┌────────────────┐ │
                │  │ flights        │ │
                │  ├────────────────┤ │
                │  │ tickets        │ │
                │  ├────────────────┤ │
                │  │ error_logs     │ │
                │  └────────────────┘ │
                └────────────────────┘
```

---

## Request Flow - Book a Ticket

```
REQUEST: POST /api/tickets/book
BODY: {"flightNumber": "VN123", "passengerName": "  john doe  "}

                            │
                            ▼
                    ┌───────────────────┐
                    │   Controller      │
                    │  • Validate null  │
                    │  • Validate empty │
                    └─────────┬─────────┘
                              │
                              ▼
                    ┌──────────────────────────────┐
                    │ DataSanitizationAspect       │
                    │ @Around bookTicket()         │
                    ├──────────────────────────────┤
                    │ 1. Get args: Object[]        │
                    │ 2. args[1] = "  john doe  "  │
                    │ 3. Trim: "john doe"          │
                    │ 4. Uppercase: "JOHN DOE"     │
                    │ 5. args[1] = "JOHN DOE"      │
                    │ 6. proceed(args)             │
                    └─────────┬────────────────────┘
                              │
                              ▼
                    ┌──────────────────────────┐
                    │ BusinessRuleEnforcement  │
                    │ @Before cancelTicket()   │
                    │ (not applicable for book)│
                    └─────────┬────────────────┘
                              │
                              ▼
                    ┌──────────────────────────┐
                    │ TicketService.bookTicket│
                    │ ("VN123", "JOHN DOE")   │
                    ├──────────────────────────┤
                    │ 1. Find flight VN123    │
                    │ 2. Check seats > 0      │
                    │ 3. Create ticket        │
                    │ 4. Save to DB           │
                    │ 5. Update seat count    │
                    │ 6. Return ticket       │
                    └─────────┬────────────────┘
                              │
                              ▼
                    ┌──────────────────────┐
                    │ Return Response:     │
                    │ TicketId: 1          │
                    │ Message: Booked      │
                    │ Name: JOHN DOE       │
                    └──────────┬───────────┘
                               │
                               ▼
                    HTTP 200 - Success
```

---

## Request Flow - Cancel Ticket (Failure Case)

```
REQUEST: POST /api/tickets/cancel/1

                            │
                            ▼
                    ┌────────────────────┐
                    │   Controller       │
                    │  • Validate ID     │
                    └─────────┬──────────┘
                              │
                              ▼
                    ┌─────────────────────────────┐
                    │ BusinessRuleEnforcementAsp │
                    │ @Before cancelTicket(1)    │
                    ├─────────────────────────────┤
                    │ 1. Get ticketId = 1        │
                    │ 2. Log cancellation        │
                    │ 3. Continue to service     │
                    └─────────┬───────────────────┘
                              │
                              ▼
                    ┌────────────────────────────┐
                    │ TicketService.cancelTicket│
                    ├────────────────────────────┤
                    │ 1. Find ticket ID=1        │
                    │ 2. Get flight info         │
                    │ 3. Check: Hours < 24?      │
                    │ 4. YES → Throw exception   │
                    │    "Cannot cancel..."      │
                    │ ✗ EXCEPTION THROWN         │
                    └─────────┬───────────────────┘
                              │
                              ▼
                    ┌──────────────────────────┐
                    │ FailureLoggingAspect     │
                    │ @AfterThrowing           │
                    ├──────────────────────────┤
                    │ 1. Catch exception       │
                    │ 2. Get method name       │
                    │ 3. Get exception msg     │
                    │ 4. Create ErrorLog       │
                    │ 5. Save to DB            │
                    │ 6. Propagate exception   │
                    └─────────┬────────────────┘
                              │
                              ▼
                    ┌──────────────────────┐
                    │ Controller catches   │
                    │ exception            │
                    └─────────┬────────────┘
                              │
                              ▼
              HTTP 400 - Error response
            "Cannot cancel within 24 hours"

[Database Updated]
error_logs table now contains:
┌─────────────────────────────────────────┐
│ timestamp: 2024-01-15 12:34:56          │
│ methodName: cancelTicket                │
│ exceptionMessage: Cannot cancel...      │
└─────────────────────────────────────────┘
```

---

## AOP Aspect Interactions

```
                    ┌─────────────────────────────────────┐
                    │     Method Call: bookTicket()       │
                    └──────────────┬──────────────────────┘
                                   │
                                   ▼
                    ┌────────────────────────────────────────┐
                    │  DataSanitizationAspect (@Around)      │
                    │  "Before" phase                        │
                    ├────────────────────────────────────────┤
                    │  • Intercept method entry              │
                    │  • Modify parameters                   │
                    │  • Call proceed()                      │
                    └────────────────┬─────────────────────┘
                                     │
                                     ▼
                    ┌────────────────────────────────────────┐
                    │  TicketService.bookTicket()            │
                    │  "Actual Method"                       │
                    ├────────────────────────────────────────┤
                    │  • Find flight                         │
                    │  • Check availability                  │
                    │  • Create ticket                       │
                    └────────────────┬─────────────────────┘
                                     │
           ┌─────────────────────────┘
           │
           ├─ NORMAL EXECUTION ──────────────────┐
           │                                     │
           ▼                                     ▼
  ┌──────────────────────┐         ┌─────────────────────────────┐
  │ NO EXCEPTION         │         │ EXCEPTION THROWN             │
  ├──────────────────────┤         ├─────────────────────────────┤
  │ Return result        │         │ Catch exception              │
  │ (back to @Around)    │         │ Jump to @AfterThrowing      │
  │ @Around returns      │         └────────┬────────────────────┘
  │ to Controller        │                  │
  │ → HTTP 200           │                  ▼
  └──────────────────────┘         ┌─────────────────────────────┐
                                   │ FailureLoggingAspect        │
                                   │ @AfterThrowing              │
                                   ├─────────────────────────────┤
                                   │ • Catch exception            │
                                   │ • Log to database            │
                                   │ • Rethrow exception          │
                                   │ → HTTP 400/500              │
                                   └─────────────────────────────┘
```

---

## Database Entity Relationships

```
┌──────────────────────────────────────┐
│           Flights                    │
├──────────────────────────────────────┤
│ id (PK)                              │
│ flightNumber (UNIQUE)                │
│ departureTime                        │
│ availableSeats                       │
└──────────────────┬───────────────────┘
                   │
                   │ 1:N (one flight has many tickets)
                   │
                   ▼
┌──────────────────────────────────────┐
│           Tickets                    │
├──────────────────────────────────────┤
│ id (PK)                              │
│ passengerName                        │
│ flightId (FK → Flights.id)           │
│ status (BOOKED/CANCELED)             │
└──────────────────────────────────────┘


┌──────────────────────────────────────┐
│         ErrorLogs                    │
├──────────────────────────────────────┤
│ id (PK)                              │
│ timestamp                            │
│ methodName                           │
│ exceptionMessage                     │
└──────────────────────────────────────┘
(Standalone - logs errors from any method)
```

---

## Data Transformation Flow

```
User Input (Controller)
        │
        ├─ Flight Number: "VN123" ──────────────────────┐
        │                                                │
        └─ Passenger Name: "  john doe  "               │
                           │                            │
                           ▼                            │
          ┌────────────────────────────────┐            │
          │ DataSanitizationAspect         │            │
          │ Transformation                 │            │
          ├────────────────────────────────┤            │
          │ TRIM: "  john doe  " ──→ "john doe"         │
          │ UPPER: "john doe" ──→ "JOHN DOE"          │
          └────────────────┬───────────────┘            │
                           │                            │
                           ▼                            │
        Service Layer   ┌──────────────────────────┐   │
                        │ bookTicket(             │   │
                        │ "VN123",               │ │  │
                        │ "JOHN DOE"    ◄────────┴──┘  
                        │ )                      │
                        │                        │
        Database        │ INSERT Ticket          │
                        │ passengerName: "JOHN DOE"
                        │ flightId: 123          │
                        │ status: "BOOKED"       │
                        └────────────────────────┘
```

---

## Error Handling & Logging Flow

```
┌───────────────────────────────────────────┐
│      Service Method Execution             │
└───────────────────────┬───────────────────┘
                        │
                ┌───────┴────────┐
                │                │
                ▼                ▼
        SUCCESS CASE    ERROR CASE
        Normal exit     Exception thrown
                │                │
                │         ┌──────▼──────────────┐
                │         │ FailureLoggingAspect│
                │         │ @AfterThrowing      │
                │         ├────────────────────┤
                │         │ 1. Catch exception  │
                │         │ 2. Get:             │
                │         │    - Method name    │
                │         │    - Message        │
                │         │    - Timestamp      │
                │         │ 3. Create ErrorLog  │
                │         │ 4. Save to DB       │
                │         │ 5. Rethrow          │
                │         └────────┬────────────┘
                │                  │
                └──────────┬───────┬┘
                           │       │
                           ▼       ▼
                    ┌──────────────────────┐
                    │ Return to Controller │
                    │ HTTP 200 or 400/500  │
                    └──────────────────────┘
```

---

## AOP Pointcut Matching

```
Service Layer Methods
├── bookTicket(String, String)
│   ├─ Matched by: @Around DataSanitizationAspect
│   ├─ Matched by: @AfterThrowing FailureLoggingAspect
│   └─ NOT matched by: @Before BusinessRuleEnforcement
│
├── cancelTicket(Long)
│   ├─ Matched by: @Before BusinessRuleEnforcement
│   ├─ Matched by: @AfterThrowing FailureLoggingAspect
│   └─ NOT matched by: @Around DataSanitization
│
└── (Other methods)
    └─ Matched by: @AfterThrowing FailureLoggingAspect only
```

---

## Complete Example: Booking Flow with All Components

```
1. HTTP POST /api/tickets/book
   {"flightNumber": "VN123", "passengerName": "  john doe  "}
   
                            │
                            ▼
2. TicketController.bookTicket(BookingRequest)
   ✓ Validate not empty/null
   ✓ Call service.bookTicket("VN123", "  john doe  ")
   
                            │
                            ▼
3. DataSanitizationAspect @Around
   Object[] args = ["VN123", "  john doe  "]
   args[1] = "JOHN DOE"
   joinPoint.proceed(args)
   
                            │
                            ▼
4. TicketService.bookTicket("VN123", "JOHN DOE")
   ✓ Find flight VN123 from DB
   ✓ Check availableSeats > 0
   ✓ Create Ticket object
   ✓ Save ticket to DB
   ✓ Update flight seats
   ✓ Return ticket entity
   
                            │
                            ▼
5. Return to Controller
   HTTP 200 OK
   {
     "ticketId": 1,
     "message": "Ticket booked successfully",
     "passengerName": "JOHN DOE"
   }
   
                            │
                            ▼
6. HTTP Response sent to client
   ✓ Passenger sees "JOHN DOE"
   ✓ Ticket successfully created in database
```

---

## Summary

This architecture demonstrates:
- ✅ **Separation of Concerns**: Each layer has specific responsibility
- ✅ **AOP Implementation**: Aspects handle cross-cutting concerns
- ✅ **Clean Code**: Business logic separated from infrastructure
- ✅ **Error Handling**: Comprehensive exception logging
- ✅ **Data Validation**: Multiple levels of validation
- ✅ **Database Operations**: JPA/Hibernate abstraction

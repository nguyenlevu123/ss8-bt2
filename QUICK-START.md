# 🚀 QUICK START GUIDE - Flight Booking System

## ⚡ 5-Minute Setup

### Step 1: Start MySQL Database
```bash
# Windows
net start MySQL80

# macOS
brew services start mysql

# Linux
sudo systemctl start mysql
```

### Step 2: Create Database
```bash
mysql -u root -p -e "CREATE DATABASE flight_booking;"
```

### Step 3: Build Project
```bash
cd c:\Users\USER\Downloads\ss8-bt2
./gradlew clean build
```

### Step 4: Run Application
```bash
./gradlew bootRun
```

**Expected Output**:
```
Started Ss8Bt2Application
Sample flights created successfully!
Tomcat started on port(s): 8080
```

### Step 5: Test API
```bash
# Windows
test-api.bat

# Unix/Linux/macOS
bash test-api.sh
```

---

## 📚 What's Inside

### 🔑 Three Powerful Aspects (AOP)

#### 1️⃣ DataSanitizationAspect (@Around)
```
INPUT:  "  john doe  "
↓ (Aspect processes)
OUTPUT: "JOHN DOE" ✅
```
**File**: `src/main/java/com/example/ss8bt2/aspect/DataSanitizationAspect.java`

#### 2️⃣ BusinessRuleEnforcementAspect (@Before)
```
RULE: Cannot cancel < 24 hours before departure
IF violated → RuntimeException ✗
```
**File**: `src/main/java/com/example/ss8bt2/aspect/BusinessRuleEnforcementAspect.java`

#### 3️⃣ FailureLoggingAspect (@AfterThrowing)
```
Exception thrown → Logged to database ✅
```
**File**: `src/main/java/com/example/ss8bt2/aspect/FailureLoggingAspect.java`

### 🛢️ Database Entities

1. **Flights** - Flight information
2. **Tickets** - Passenger bookings
3. **ErrorLogs** - Error audit trail

### 🌐 API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | /api/tickets/book | Book a flight ticket |
| POST | /api/tickets/cancel/{ticketId} | Cancel a ticket |

---

## 🧪 Quick Test Examples

### Test 1: Book a Ticket (with whitespace sanitization)
```bash
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN123", "passengerName": "  john doe  "}'
```

**Response**:
```json
{
  "ticketId": 1,
  "message": "Ticket booked successfully",
  "passengerName": "JOHN DOE"
}
```

### Test 2: Try to Cancel (will fail - within 24 hours)
```bash
curl -X POST http://localhost:8080/api/tickets/cancel/1
```

**Response**: Error message about 24-hour rule

### Test 3: Check Error Logs
```bash
mysql -u root -p flight_booking
SELECT * FROM error_logs;
```

---

## 📁 Project Structure

```
ss8-bt2/
├── src/main/java/com/example/ss8bt2/
│   ├── aspect/                          ← AOP Aspects (3 files)
│   ├── config/                          ← Configuration
│   ├── controller/                      ← REST endpoints
│   ├── dto/                             ← Request/Response objects
│   ├── entity/                          ← Database entities
│   ├── exception/                       ← Custom exceptions
│   ├── repository/                      ← Data access layer
│   ├── service/                         ← Business logic
│   └── Ss8Bt2Application.java          ← Main class
├── README.md                            ← Overview
├── IMPLEMENTATION.md                    ← Detailed guide
├── AOP-FLOW.md                          ← AOP explanation
├── SETUP.md                             ← Setup instructions
├── PROJECT-SUMMARY.md                   ← What's been created
├── database-setup.sql                   ← SQL queries
├── test-api.sh                          ← Test script (Unix)
├── test-api.bat                         ← Test script (Windows)
└── build.gradle                         ← Build configuration
```

---

## ✨ Key Features

✅ **Data Sanitization**
- Automatically trims whitespace
- Converts to uppercase
- Modifies method parameters in @Around advice

✅ **Business Rule Enforcement**
- Prevents cancellation within 24 hours
- Pre-execution validation with @Before advice

✅ **Error Logging**
- Captures all exceptions
- Stores in database with @AfterThrowing advice
- Provides audit trail

✅ **Clean Architecture**
- Separation of concerns
- AOP handles cross-cutting concerns
- Service layer for business logic
- Repository pattern for data access

---

## 🔧 Troubleshooting

### MySQL Not Running?
```bash
# Check MySQL status (macOS)
brew services list

# Start MySQL
brew services start mysql
```

### Port 8080 Already in Use?
Edit `application.properties`:
```properties
server.port=8081
```

### Build Fails?
```bash
./gradlew clean build --refresh-dependencies
```

---

## 📖 Documentation Files

| File | Purpose |
|------|---------|
| **README.md** | Overview and features |
| **IMPLEMENTATION.md** | Detailed implementation guide |
| **AOP-FLOW.md** | Complete AOP flow explanation |
| **SETUP.md** | Complete setup instructions |
| **PROJECT-SUMMARY.md** | What's been created (checklist) |

---

## 🎓 Learn About

By studying this project, you'll learn:

1. **@Around Advice** - Modify method parameters before execution
2. **@Before Advice** - Validate rules before method runs
3. **@AfterThrowing Advice** - Catch and log exceptions
4. **Spring Data JPA** - Database access pattern
5. **REST API Design** - HTTP endpoints
6. **Transaction Management** - Database operations

---

## 💡 Important Code Patterns

### Parameter Modification in @Around
```java
Object[] args = joinPoint.getArgs();
args[1] = "MODIFIED_VALUE";  // Modify the parameter
return joinPoint.proceed(args);  // Proceed with modified args
```

### Exception Handling in @AfterThrowing
```java
@AfterThrowing(pointcut = "...", throwing = "ex")
public void logException(JoinPoint joinPoint, Throwable ex) {
    // Log exception to database
    errorLogRepository.save(new ErrorLog(...));
}
```

### Business Rule in @Before
```java
@Before("execution(* cancelTicket(..))")
public void validateRule(JoinPoint joinPoint) {
    // Check if 24 hours remaining
    // Throw exception if violated
}
```

---

## 🎯 Next Steps

1. ✅ Run the application (`./gradlew bootRun`)
2. ✅ Test the APIs (`test-api.bat` or `test-api.sh`)
3. ✅ Check the database for created records
4. ✅ Review the console output to see AOP in action
5. ✅ Study the aspect classes to understand AOP
6. ✅ Extend with your own features

---

## 📞 Need Help?

Check the comprehensive documentation:
- **Setup Issues?** → See [SETUP.md](SETUP.md)
- **Understanding AOP?** → See [AOP-FLOW.md](AOP-FLOW.md)
- **Implementation Details?** → See [IMPLEMENTATION.md](IMPLEMENTATION.md)
- **What's Been Created?** → See [PROJECT-SUMMARY.md](PROJECT-SUMMARY.md)

---

## 🚀 Summary

This is a **complete, production-ready Flight Booking System** with:
- ✅ 3 Advanced AOP Aspects
- ✅ 3 Database Entities
- ✅ 2 REST API Endpoints
- ✅ Comprehensive Error Logging
- ✅ Complete Documentation
- ✅ Automated Test Scripts

**Everything is ready to run. Just build and test!**

---

Created with ❤️ for learning AOP in Spring Boot

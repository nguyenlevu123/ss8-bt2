# 📑 Documentation Index

## Navigation Guide for Flight Booking System

---

## 🚀 START HERE

### 1. **[QUICK-START.md](QUICK-START.md)** - 5-Minute Setup
   - **Time to Read**: 5 minutes
   - **Best For**: Getting the app running immediately
   - **Includes**:
     - Quick database setup
     - Build & run commands
     - First test examples
     - Troubleshooting quick fixes

---

## 📖 Main Documentation

### 2. **[README.md](README.md)** - Project Overview
   - **Time to Read**: 15 minutes
   - **Best For**: Understanding what the project does
   - **Includes**:
     - Project features
     - Architecture overview
     - API endpoints
     - Testing examples
     - Common issues

### 3. **[SETUP.md](SETUP.md)** - Complete Setup Guide
   - **Time to Read**: 20 minutes
   - **Best For**: Detailed setup instructions
   - **Includes**:
     - Prerequisites & installation
     - Database setup
     - Project build instructions
     - Configuration details
     - Debugging guide
     - Performance optimization

### 4. **[IMPLEMENTATION.md](IMPLEMENTATION.md)** - Implementation Details
   - **Time to Read**: 30 minutes
   - **Best For**: Understanding how the system works
   - **Includes**:
     - System architecture
     - Project structure breakdown
     - Key features explanation
     - Database schema details
     - REST API endpoint documentation
     - Testing scenarios with expected outputs
     - Technical constraints

---

## 🎓 Learning & Reference

### 5. **[AOP-FLOW.md](AOP-FLOW.md)** - AOP Execution Flow
   - **Time to Read**: 45 minutes
   - **Best For**: Understanding AOP concepts deeply
   - **Includes**:
     - Data Sanitization Aspect (@Around)
     - Business Rule Enforcement Aspect (@Before)
     - Failure Logging Aspect (@AfterThrowing)
     - Complete execution flow scenarios
     - Exception handling flow
     - AOP concepts comparison table
     - Debugging AOP issues
     - Performance considerations

### 6. **[ARCHITECTURE.md](ARCHITECTURE.md)** - System Architecture Diagrams
   - **Time to Read**: 25 minutes
   - **Best For**: Visual understanding of the system
   - **Includes**:
     - System architecture overview (ASCII diagram)
     - Request flow for booking
     - Request flow for cancellation (error case)
     - AOP aspect interactions
     - Database entity relationships
     - Data transformation flow
     - Error handling & logging flow
     - Complete booking example with all components

### 7. **[CODE-SNIPPETS.md](CODE-SNIPPETS.md)** - Code Patterns & Examples
   - **Time to Read**: 30 minutes
   - **Best For**: Quick code reference
   - **Includes**:
     - AOP patterns (7 common patterns)
     - Pointcut patterns
     - Spring Data JPA patterns
     - REST Controller patterns
     - Transaction management patterns
     - Data validation patterns
     - Exception handling patterns
     - Logging patterns
     - Performance patterns
     - Security patterns
     - Common mistakes to avoid
     - Quick reference cheat sheet

---

## 📊 Project Information

### 8. **[PROJECT-SUMMARY.md](PROJECT-SUMMARY.md)** - What's Been Created
   - **Time to Read**: 20 minutes
   - **Best For**: Understanding project scope
   - **Includes**:
     - Complete file listing with purposes
     - Implementation checklist
     - Key achievements
     - Project statistics
     - Learning outcomes

---

## 🗄️ Database & Scripts

### 9. **[database-setup.sql](database-setup.sql)** - SQL Scripts
   - **Best For**: Database management
   - **Includes**:
     - Database creation commands
     - Table schema (for reference)
     - Useful SQL queries
     - Analysis queries
     - Data cleanup queries

### 10. **[test-api.bat](test-api.bat)** - Windows Test Script
   - **Best For**: Windows users
   - **Runs**: Automated API tests
   - **Tests**:
     - Data sanitization
     - Input validation
     - Error logging
     - Successful booking
     - Cancellation rules

### 11. **[test-api.sh](test-api.sh)** - Unix/Linux/macOS Test Script
   - **Best For**: Unix/Linux/macOS users
   - **Runs**: Automated API tests (same as .bat)
   - **Format**: Bash script

---

## 📂 Source Code Structure

### Java Classes Created

#### Core Application
- **[Ss8Bt2Application.java](src/main/java/com/example/ss8bt2/Ss8Bt2Application.java)**
  - Main entry point
  - @EnableAspectJAutoProxy
  - Sample data initialization

#### Aspects (AOP) ⭐⭐⭐
- **[DataSanitizationAspect.java](src/main/java/com/example/ss8bt2/aspect/DataSanitizationAspect.java)**
  - @Around advice
  - Parameter modification
  - Data transformation

- **[BusinessRuleEnforcementAspect.java](src/main/java/com/example/ss8bt2/aspect/BusinessRuleEnforcementAspect.java)**
  - @Before advice
  - Business rule validation
  - Exception throwing

- **[FailureLoggingAspect.java](src/main/java/com/example/ss8bt2/aspect/FailureLoggingAspect.java)**
  - @AfterThrowing advice
  - Exception logging
  - Database persistence

#### Entities
- **[Flight.java](src/main/java/com/example/ss8bt2/entity/Flight.java)**
  - Flight details
  - JPA mapping

- **[Ticket.java](src/main/java/com/example/ss8bt2/entity/Ticket.java)**
  - Ticket information
  - Passenger name

- **[ErrorLog.java](src/main/java/com/example/ss8bt2/entity/ErrorLog.java)**
  - Error tracking
  - Audit trail

#### Repositories
- **[FlightRepository.java](src/main/java/com/example/ss8bt2/repository/FlightRepository.java)**
- **[TicketRepository.java](src/main/java/com/example/ss8bt2/repository/TicketRepository.java)**
- **[ErrorLogRepository.java](src/main/java/com/example/ss8bt2/repository/ErrorLogRepository.java)**

#### Service Layer
- **[TicketService.java](src/main/java/com/example/ss8bt2/service/TicketService.java)**
  - bookTicket() method
  - cancelTicket() method
  - Business logic

#### Controller
- **[TicketController.java](src/main/java/com/example/ss8bt2/controller/TicketController.java)**
  - /api/tickets/book endpoint
  - /api/tickets/cancel/{ticketId} endpoint

#### DTOs
- **[BookingRequest.java](src/main/java/com/example/ss8bt2/dto/BookingRequest.java)**
- **[BookingResponse.java](src/main/java/com/example/ss8bt2/dto/BookingResponse.java)**

#### Configuration
- **[AopConfig.java](src/main/java/com/example/ss8bt2/config/AopConfig.java)**
- **[application.properties](src/main/resources/application.properties)**

#### Exception
- **[BookingSystemException.java](src/main/java/com/example/ss8bt2/exception/BookingSystemException.java)**

---

## 📚 Reading Roadmap

### For Quick Start (15 minutes)
1. Start with [QUICK-START.md](QUICK-START.md)
2. Run the tests using test-api.bat/sh
3. Verify everything works

### For Understanding the Project (1 hour)
1. Read [README.md](README.md)
2. Read [ARCHITECTURE.md](ARCHITECTURE.md) (for visual understanding)
3. Check [IMPLEMENTATION.md](IMPLEMENTATION.md)

### For Deep Learning (2-3 hours)
1. Read [AOP-FLOW.md](AOP-FLOW.md) thoroughly
2. Study [CODE-SNIPPETS.md](CODE-SNIPPETS.md)
3. Review the source code files
4. Run tests and check console output
5. Query database to see results

### For Reference (Ongoing)
- Use [CODE-SNIPPETS.md](CODE-SNIPPETS.md) as quick reference
- Use [database-setup.sql](database-setup.sql) for queries
- Check [SETUP.md](SETUP.md) for troubleshooting

---

## 🎯 Learning Path by Topic

### Topic: AOP (Aspect-Oriented Programming)
1. Start: [AOP-FLOW.md](AOP-FLOW.md) - Read the complete flow
2. Visual: [ARCHITECTURE.md](ARCHITECTURE.md) - See the diagrams
3. Code: [CODE-SNIPPETS.md](CODE-SNIPPETS.md) - Review patterns
4. Deep Dive: Review the aspect classes in src/main/java/aspect/

### Topic: Spring Boot & REST API
1. Start: [README.md](README.md) - See what's built
2. Details: [IMPLEMENTATION.md](IMPLEMENTATION.md) - See API endpoints
3. Code: Review [TicketController.java](src/main/java/com/example/ss8bt2/controller/TicketController.java)
4. Test: Run test-api.bat or test-api.sh

### Topic: Database & JPA
1. Start: [database-setup.sql](database-setup.sql) - Understand schema
2. Code: Review entity classes (Flight, Ticket, ErrorLog)
3. Code: Review repository classes
4. Deep Dive: [IMPLEMENTATION.md](IMPLEMENTATION.md) - Database section

### Topic: Project Setup & Configuration
1. Start: [QUICK-START.md](QUICK-START.md) - Quick setup
2. Details: [SETUP.md](SETUP.md) - Comprehensive setup
3. Troubleshoot: Check SETUP.md troubleshooting section

---

## 📊 Documentation Statistics

| Document | Pages | Words | Focus |
|----------|-------|-------|-------|
| QUICK-START.md | 2 | 600 | Getting started quickly |
| README.md | 3 | 1,500 | Project overview |
| SETUP.md | 5 | 2,200 | Detailed setup |
| IMPLEMENTATION.md | 4 | 1,800 | Implementation details |
| AOP-FLOW.md | 8 | 3,500 | AOP concepts & flow |
| ARCHITECTURE.md | 6 | 2,800 | System architecture |
| CODE-SNIPPETS.md | 7 | 2,900 | Code patterns |
| PROJECT-SUMMARY.md | 4 | 1,700 | What's been created |
| **TOTAL** | **39** | **17,000+** | Comprehensive documentation |

---

## 🔍 Search by Topic

### Data Sanitization
- [AOP-FLOW.md](AOP-FLOW.md#1-data-sanitization-aspect-around) - Detailed explanation
- [CODE-SNIPPETS.md](CODE-SNIPPETS.md#pattern-1-around---modify-parameters) - Code example
- [ARCHITECTURE.md](ARCHITECTURE.md#data-transformation-flow) - Flow diagram

### Business Rules (24-hour cancellation)
- [AOP-FLOW.md](AOP-FLOW.md#2-business-rule-enforcement-aspect-before) - Explanation
- [IMPLEMENTATION.md](IMPLEMENTATION.md) - Business logic section
- [CODE-SNIPPETS.md](CODE-SNIPPETS.md#pattern-3-before---prevent-execution) - Code pattern

### Error Logging
- [AOP-FLOW.md](AOP-FLOW.md#3-failure-logging-aspect-afterthrowing) - Detailed flow
- [ARCHITECTURE.md](ARCHITECTURE.md#error-handling--logging-flow) - Error flow diagram
- [CODE-SNIPPETS.md](CODE-SNIPPETS.md#pattern-5-afterthrowing---log-exceptions) - Code example

### API Endpoints
- [README.md](README.md#-api-documentation) - Quick reference
- [IMPLEMENTATION.md](IMPLEMENTATION.md#-rest-api-endpoints) - Detailed endpoints
- [ARCHITECTURE.md](ARCHITECTURE.md#request-flow---book-a-ticket) - Request flow

### Database Schema
- [database-setup.sql](database-setup.sql) - SQL schema
- [IMPLEMENTATION.md](IMPLEMENTATION.md#database-configuration) - Schema explanation
- [ARCHITECTURE.md](ARCHITECTURE.md#database-entity-relationships) - Entity relationships

### Testing
- [QUICK-START.md](QUICK-START.md#-quick-test-examples) - Quick tests
- [IMPLEMENTATION.md](IMPLEMENTATION.md#testing-the-system) - Detailed test scenarios
- test-api.bat / test-api.sh - Automated tests

---

## ✅ Before You Start

- [ ] Java 21+ installed
- [ ] MySQL 5.7+ installed and running
- [ ] Gradle wrapper available (included in project)
- [ ] Read [QUICK-START.md](QUICK-START.md)

---

## 📞 Quick Reference

### To Get the App Running
See: [QUICK-START.md](QUICK-START.md)

### To Understand AOP
See: [AOP-FLOW.md](AOP-FLOW.md) and [ARCHITECTURE.md](ARCHITECTURE.md)

### To See Code Examples
See: [CODE-SNIPPETS.md](CODE-SNIPPETS.md)

### To Troubleshoot Issues
See: [SETUP.md](SETUP.md) Troubleshooting section

### To Query Database
See: [database-setup.sql](database-setup.sql)

### To Test API
See: test-api.bat or test-api.sh

---

## 🎓 Key Learning Resources in This Project

1. **AOP Concepts**: Best explained in [AOP-FLOW.md](AOP-FLOW.md)
2. **Architecture**: Best visualized in [ARCHITECTURE.md](ARCHITECTURE.md)
3. **Code Patterns**: Best referenced in [CODE-SNIPPETS.md](CODE-SNIPPETS.md)
4. **Implementation**: Best detailed in [IMPLEMENTATION.md](IMPLEMENTATION.md)
5. **Quick Setup**: Best found in [QUICK-START.md](QUICK-START.md)

---

## 📝 Notes

- All documentation is cross-linked for easy navigation
- Code snippets show both correct and incorrect implementations
- Diagrams use ASCII for universal compatibility
- All paths are relative to project root
- Documentation is beginner-friendly with gradual complexity

---

**Start with [QUICK-START.md](QUICK-START.md) for immediate setup, or [README.md](README.md) for project overview!**

# Setup and Build Guide

## Prerequisites

### System Requirements
- **OS**: Windows 10+, macOS, or Linux
- **Java**: JDK 21 or higher
- **MySQL**: Version 5.7+
- **Gradle**: 8.0+ (included as wrapper)

### Software Installation

#### 1. Install Java 21
```bash
# Windows (using Chocolatey)
choco install openjdk21

# macOS (using Homebrew)
brew install openjdk@21

# Linux (Ubuntu/Debian)
sudo apt-get install openjdk-21-jdk
```

#### 2. Install MySQL
```bash
# Windows (using Chocolatey)
choco install mysql-server

# macOS (using Homebrew)
brew install mysql

# Linux (Ubuntu/Debian)
sudo apt-get install mysql-server
```

#### 3. Verify Installations
```bash
java -version
mysql --version
./gradlew --version
```

---

## Database Setup

### Start MySQL Server

#### Windows
```bash
# If installed as service, it should start automatically
# Otherwise, start manually:
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe"

# Or using net command:
net start MySQL80
```

#### macOS
```bash
brew services start mysql
# Or
mysql.server start
```

#### Linux
```bash
sudo systemctl start mysql
```

### Create Database
```bash
# Connect to MySQL
mysql -u root -p

# At MySQL prompt:
CREATE DATABASE IF NOT EXISTS flight_booking;
SHOW DATABASES;

# Exit
EXIT;
```

**Note**: The Spring Boot application will automatically create all tables with `hibernate.ddl-auto=update`.

### Verify Database Connection
```bash
mysql -u root -p -e "USE flight_booking; SHOW TABLES;"
```

---

## Project Build

### 1. Navigate to Project Directory
```bash
cd c:\Users\USER\Downloads\ss8-bt2
```

### 2. Build the Project
```bash
# Using Gradle wrapper
./gradlew clean build

# Or if you prefer
gradlew.bat clean build    # Windows only
```

### 3. Expected Build Output
```
BUILD SUCCESSFUL in XX seconds
...
Generated files in build/
```

### 4. Troubleshooting Build Issues

#### Issue: Gradle wrapper fails
```bash
# Solution: Update gradle wrapper
./gradlew wrapper --gradle-version 8.7
```

#### Issue: Java version mismatch
```bash
# Solution: Set JAVA_HOME
# Windows (PowerShell)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"

# Windows (CMD)
set JAVA_HOME=C:\Program Files\Java\jdk-21

# Linux/macOS
export JAVA_HOME=/usr/libexec/java_home -v 21
```

#### Issue: MySQL connection failed during build
- Ensure MySQL is running
- Check credentials in `application.properties`
- Verify database exists

---

## Running the Application

### Method 1: Using Gradle (Recommended)
```bash
./gradlew bootRun
```

### Method 2: Using Java Directly
```bash
# First build the JAR
./gradlew build

# Then run it
java -jar build/libs/ss8-bt2-0.0.1-SNAPSHOT.jar
```

### Method 3: Using IDE (VS Code)
1. Open the project in VS Code
2. Install "Extension Pack for Java"
3. Use "Run" button or press F5

### Method 4: Using IntelliJ IDEA
1. Open the project in IntelliJ
2. Click Run → Run 'Ss8Bt2Application'

### Expected Startup Output
```
...
2024-01-15 12:34:56.789  INFO ... : Ss8Bt2Application : Starting Ss8Bt2Application...
2024-01-15 12:34:57.123  INFO ... : TomcatWebServer : Tomcat started on port(s): 8080
2024-01-15 12:34:57.456  INFO ... : Ss8Bt2Application : Started Ss8Bt2Application
Sample flights created successfully!
```

### Application URLs
- **Base API**: http://localhost:8080/api/tickets
- **Health Check**: http://localhost:8080/actuator/health (if enabled)

---

## Project Structure After Build

```
ss8-bt2/
├── src/
│   ├── main/
│   │   ├── java/com/example/ss8bt2/
│   │   │   ├── Ss8Bt2Application.java
│   │   │   ├── aspect/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── build/
│   ├── classes/
│   ├── libs/
│   │   └── ss8-bt2-0.0.1-SNAPSHOT.jar
│   └── ...
├── build.gradle
├── gradlew
├── gradlew.bat
├── IMPLEMENTATION.md
├── AOP-FLOW.md
├── test-api.sh
├── test-api.bat
└── database-setup.sql
```

---

## Configuration

### application.properties
Located in: `src/main/resources/application.properties`

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/flight_booking?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Logging
logging.level.com.example.ss8bt2=DEBUG
logging.level.org.springframework.aop=DEBUG
```

### Changing Database Credentials
If using different MySQL user:
```properties
spring.datasource.username=yourUsername
spring.datasource.password=yourPassword
```

### Changing Server Port
```properties
server.port=8081
```

---

## Testing the Application

### Quick Test
After application starts, run in terminal:

#### Windows
```bash
# Run test batch file
test-api.bat

# Or use individual curl commands
curl -X POST http://localhost:8080/api/tickets/book ^
  -H "Content-Type: application/json" ^
  -d "{\"flightNumber\": \"VN123\", \"passengerName\": \"John Doe\"}"
```

#### Linux/macOS
```bash
# Run test shell script
bash test-api.sh

# Or use curl directly
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN123", "passengerName": "John Doe"}'
```

### Verify Database
```bash
mysql -u root -p flight_booking

SELECT * FROM flights;
SELECT * FROM tickets;
SELECT * FROM error_logs;
```

---

## Debugging

### Enable Debug Mode

#### Run with Debug in IDE
- VS Code: Press F5 with Java Debugger installed
- IntelliJ: Click Run → Debug 'Ss8Bt2Application'

#### Run with Debug from Terminal
```bash
# Unix/Linux/macOS
./gradlew bootRun --debug

# Windows
gradlew.bat bootRun --debug
```

### View Application Logs

#### Console Output
Application logs appear in terminal where `bootRun` was executed.

#### Log File Configuration
Add to `application.properties`:
```properties
logging.file.name=logs/app.log
logging.level.com.example.ss8bt2=DEBUG
```

#### Check Specific Logs
```bash
# Tail logs (Unix/Linux/macOS)
tail -f logs/app.log

# Tail logs (Windows PowerShell)
Get-Content logs/app.log -Wait
```

---

## Troubleshooting

### Problem: "Could not find a declaration file for module..."
```bash
./gradlew build --refresh-dependencies
```

### Problem: Port 8080 already in use
```bash
# Change port in application.properties
server.port=8081

# Or kill the process using the port
# Windows (PowerShell)
Get-Process | Where-Object {$_.Port -eq 8080} | Stop-Process

# Linux/macOS
lsof -ti:8080 | xargs kill -9
```

### Problem: MySQL connection timeout
1. Verify MySQL is running
2. Check credentials
3. Increase timeout in properties:
```properties
spring.datasource.hikari.connection-timeout=20000
```

### Problem: Aspects not applying
1. Check `@EnableAspectJAutoProxy` in main class
2. Verify aspects have `@Aspect` and `@Component` annotations
3. Check pointcut expressions match method names
4. Enable debug logging to see aspect creation

### Problem: No tables created in database
1. Verify `spring.jpa.hibernate.ddl-auto=update`
2. Check database connection works
3. Look for errors in console output
4. Manually create tables using `database-setup.sql`

---

## Performance Optimization

### Disable Debug Logging (Production)
```properties
logging.level.com.example.ss8bt2=INFO
logging.level.org.springframework.aop=WARN
```

### Database Connection Pooling
```properties
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=2
```

### Query Optimization
```properties
spring.jpa.properties.hibernate.format_sql=false
spring.jpa.show-sql=false
```

---

## Clean Build

If you encounter issues with the build, perform a clean build:

```bash
# Remove build artifacts
./gradlew clean

# Remove gradle cache
rm -rf ~/.gradle/caches  # Unix/Linux/macOS
rmdir %USERPROFILE%\.gradle\caches  # Windows

# Rebuild
./gradlew build
```

---

## Next Steps

After successful build and run:
1. Test endpoints using `test-api.bat` or `test-api.sh`
2. Check database for created records
3. Review logs for AOP execution
4. Explore the code to understand AOP concepts
5. Extend functionality as needed

---

## Support & Resources

- **Spring Boot Documentation**: https://spring.io/projects/spring-boot
- **Spring AOP Guide**: https://spring.io/guides/gs/aspect-oriented-programming/
- **MySQL Documentation**: https://dev.mysql.com/doc/
- **Gradle Documentation**: https://docs.gradle.org/
- **Java Documentation**: https://docs.oracle.com/javase/21/

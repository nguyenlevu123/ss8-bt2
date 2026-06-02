# Code Snippets & Common Patterns Reference

## AOP Patterns

### Pattern 1: @Around - Modify Parameters

```java
@Around("execution(* yourPackage.YourService.methodName(..))")
public Object modifyParameters(ProceedingJoinPoint joinPoint) throws Throwable {
    Object[] args = joinPoint.getArgs();
    
    // Modify the parameters
    if (args.length > 0) {
        args[0] = processArgument(args[0]);
    }
    
    // Proceed with modified arguments
    return joinPoint.proceed(args);
}
```

**Key Points**:
- `Object[] args` contains all method parameters
- Index 0 is the first parameter, index 1 is second, etc.
- Modify the array BEFORE calling proceed()
- Pass the modified array to proceed()

---

### Pattern 2: @Around - Modify Return Value

```java
@Around("execution(* yourPackage.YourService.methodName(..))")
public Object modifyReturnValue(ProceedingJoinPoint joinPoint) throws Throwable {
    Object result = joinPoint.proceed();
    
    // Modify the return value
    if (result instanceof String) {
        return ((String) result).toUpperCase();
    }
    
    return result;
}
```

---

### Pattern 3: @Before - Prevent Execution

```java
@Before("execution(* yourPackage.YourService.deleteMethod(..))")
public void validateDeletePermission(JoinPoint joinPoint) throws Throwable {
    if (!userHasPermission()) {
        throw new SecurityException("Permission denied");
    }
    // If no exception, method will proceed
}
```

---

### Pattern 4: @Before - Extract & Log Parameters

```java
@Before("execution(* yourPackage.YourService.saveUser(..))")
public void logUserCreation(JoinPoint joinPoint) {
    Object[] args = joinPoint.getArgs();
    User user = (User) args[0];
    
    logger.info("Creating user: {}", user.getName());
    // This happens BEFORE method execution
}
```

---

### Pattern 5: @AfterThrowing - Log Exceptions

```java
@AfterThrowing(pointcut = "execution(* yourPackage.YourService.*(..))", throwing = "ex")
public void logException(JoinPoint joinPoint, Throwable ex) {
    String methodName = joinPoint.getSignature().getName();
    String exceptionType = ex.getClass().getSimpleName();
    String message = ex.getMessage();
    
    logger.error("Exception in {}: {} - {}", methodName, exceptionType, message);
    
    // Save to database or external service
    errorRepository.save(new ErrorLog(methodName, message));
}
```

---

### Pattern 6: @After - Cleanup Resources

```java
@After("execution(* yourPackage.YourService.connectToServer(..))")
public void closeConnection(JoinPoint joinPoint) {
    logger.info("Closing connection after {}", joinPoint.getSignature().getName());
    // Cleanup code here
}
```

---

### Pattern 7: @AfterReturning - Process Successful Results

```java
@AfterReturning(pointcut = "execution(* yourPackage.YourService.getData(..))", returning = "result")
public void logSuccessfulResult(JoinPoint joinPoint, Object result) {
    logger.info("Method {} returned: {}", 
               joinPoint.getSignature().getName(), 
               result);
    
    // Process result, send notifications, etc.
}
```

---

## Pointcut Patterns

### Pattern: Method Execution

```java
// Execute any method in service package
@Before("execution(* com.example.service.*.*(..))")

// Execute specific method
@Before("execution(* com.example.service.UserService.save(..))")

// Execute method with specific return type
@Before("execution(public String com.example.service.*.*(..))") 

// Execute methods with specific parameter types
@Before("execution(* com.example.service.*.*(String, int))")

// Execute methods with any parameters
@Before("execution(* com.example.service.*.*(..))")

// Execute methods with String parameter followed by any number of parameters
@Before("execution(* com.example.service.*.*(String, ..))")
```

### Pattern: Named Pointcuts

```java
@Pointcut("execution(* com.example.service.*.*(..))")
public void allServiceMethods() {}

@Before("allServiceMethods()")
public void beforeServiceMethod() {
    // Applies to all service methods
}
```

---

## Spring Data JPA Patterns

### Pattern 1: Repository Interface

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Inherited methods:
    // save(), findById(), findAll(), delete(), etc.
    
    // Custom finder methods
    User findByEmail(String email);
    List<User> findByAgeGreaterThan(int age);
}
```

### Pattern 2: Query by Example

```java
User example = new User();
example.setStatus("ACTIVE");

Example<User> query = Example.of(example);
List<User> results = userRepository.findAll(query);
```

### Pattern 3: Custom Query (JPQL)

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @Query("SELECT u FROM User u WHERE u.email = ?1")
    User findByEmail(String email);
    
    @Query("SELECT u FROM User u WHERE u.age > :age AND u.status = :status")
    List<User> findActiveUsersOlderThan(@Param("age") int age, @Param("status") String status);
}
```

---

## REST Controller Patterns

### Pattern 1: Basic GET

```java
@GetMapping("/users/{id}")
public ResponseEntity<User> getUser(@PathVariable Long id) {
    return userRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
}
```

### Pattern 2: POST with Validation

```java
@PostMapping
public ResponseEntity<?> createUser(@RequestBody @Valid User user) {
    if (user.getEmail() == null || user.getEmail().isEmpty()) {
        return ResponseEntity.badRequest().body("Email required");
    }
    
    User saved = userRepository.save(user);
    return ResponseEntity.ok(saved);
}
```

### Pattern 3: Error Handling

```java
@PostMapping
public ResponseEntity<?> createUser(@RequestBody User user) {
    try {
        User saved = userRepository.save(user);
        return ResponseEntity.ok(saved);
    } catch (DataIntegrityViolationException e) {
        return ResponseEntity.badRequest().body("Duplicate email");
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                           .body("Error: " + e.getMessage());
    }
}
```

---

## Transaction Management Patterns

### Pattern 1: Service Layer Transactions

```java
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    @Transactional  // All operations treated as single transaction
    public void transferCredits(User from, User to, double amount) {
        from.setCredits(from.getCredits() - amount);
        to.setCredits(to.getCredits() + amount);
        
        userRepository.save(from);
        userRepository.save(to);
        
        // If any operation fails, all are rolled back
    }
}
```

### Pattern 2: Read-Only Transactions

```java
@Service
public class UserService {
    @Transactional(readOnly = true)  // Optimized for read
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
```

---

## Data Validation Patterns

### Pattern 1: Controller Level

```java
@PostMapping
public ResponseEntity<?> createUser(@RequestBody User user) {
    // Validate at controller
    if (user.getName() == null || user.getName().isEmpty()) {
        return ResponseEntity.badRequest().body("Name required");
    }
    
    if (user.getEmail() == null || !user.getEmail().contains("@")) {
        return ResponseEntity.badRequest().body("Valid email required");
    }
    
    return ResponseEntity.ok(userService.save(user));
}
```

### Pattern 2: Service Level

```java
@Service
public class UserService {
    public User save(User user) {
        // Validate at service
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        
        return userRepository.save(user);
    }
}
```

### Pattern 3: Aspect Level

```java
@Aspect
@Component
public class ValidationAspect {
    @Before("execution(* com.example.service.UserService.save(..))")
    public void validateUser(JoinPoint joinPoint) {
        User user = (User) joinPoint.getArgs()[0];
        
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
    }
}
```

---

## Exception Handling Patterns

### Pattern 1: Try-Catch in Service

```java
@Service
public class UserService {
    public User findById(Long id) {
        try {
            return userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", id);
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error: ", e);
            throw new RuntimeException("Database error");
        }
    }
}
```

### Pattern 2: Global Exception Handler

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> handleNotFound(ResourceNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                           .body(e.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                           .body("Internal server error");
    }
}
```

---

## Logging Patterns

### Pattern 1: Structured Logging

```java
logger.info("User created successfully: {}", user.getId());
logger.warn("Low inventory for product: {}", product.getName());
logger.error("Failed to save user: {}", user.getEmail(), exception);
logger.debug("Fetching user details: {}", userId);
```

### Pattern 2: Aspect Logging

```java
@Aspect
@Component
public class LoggingAspect {
    @Before("execution(* com.example.service.*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        logger.info("Entering method: {} with args: {}", methodName, args);
    }
    
    @AfterReturning(pointcut = "execution(* com.example.service.*.*(..))", returning = "result")
    public void logMethodExit(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        logger.info("Exiting method: {} with result: {}", methodName, result);
    }
}
```

---

## Performance Patterns

### Pattern 1: Caching

```java
@Service
public class UserService {
    @Cacheable("users")
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    
    @CacheEvict("users")
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
```

### Pattern 2: Lazy Loading

```java
@Entity
public class User {
    @OneToMany(fetch = FetchType.LAZY)  // Load orders only when accessed
    private List<Order> orders;
}
```

### Pattern 3: Batch Processing

```java
@Service
public class UserService {
    public void processBatch(List<User> users) {
        for (int i = 0; i < users.size(); i++) {
            userRepository.save(users.get(i));
            
            if (i % 100 == 0) {
                // Flush and clear every 100 records
                entityManager.flush();
                entityManager.clear();
            }
        }
    }
}
```

---

## Security Patterns

### Pattern 1: Method-Level Security

```java
@Service
public class UserService {
    @Secured("ROLE_ADMIN")  // Only admin can call this
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
}
```

---

## Common Mistakes to Avoid

### ❌ Mistake 1: Not modifying args in @Around

```java
// WRONG
@Around("...")
public Object wrong(ProceedingJoinPoint joinPoint) throws Throwable {
    String modified = ((String) joinPoint.getArgs()[0]).toUpperCase();
    return joinPoint.proceed();  // ❌ Not passing modified value
}

// CORRECT
@Around("...")
public Object correct(ProceedingJoinPoint joinPoint) throws Throwable {
    Object[] args = joinPoint.getArgs();
    args[0] = ((String) args[0]).toUpperCase();
    return joinPoint.proceed(args);  // ✓ Passing modified args
}
```

### ❌ Mistake 2: Forgetting to call proceed()

```java
// WRONG
@Around("...")
public Object wrong(ProceedingJoinPoint joinPoint) throws Throwable {
    Object[] args = joinPoint.getArgs();
    args[0] = "modified";
    // ❌ Missing joinPoint.proceed()
}

// CORRECT
@Around("...")
public Object correct(ProceedingJoinPoint joinPoint) throws Throwable {
    Object[] args = joinPoint.getArgs();
    args[0] = "modified";
    return joinPoint.proceed(args);  // ✓ Call proceed()
}
```

### ❌ Mistake 3: Broad Pointcuts

```java
// WRONG - Too broad, affects everything
@Around("execution(* *.*(..))")
public Object tooBroad(ProceedingJoinPoint joinPoint) throws Throwable {
    return joinPoint.proceed();
}

// CORRECT - Specific to your package
@Around("execution(* com.example.service.*.*(..))")
public Object correct(ProceedingJoinPoint joinPoint) throws Throwable {
    return joinPoint.proceed();
}
```

### ❌ Mistake 4: Not handling exceptions in @Around

```java
// WRONG - Exception lost
@Around("...")
public Object wrong(ProceedingJoinPoint joinPoint) {
    try {
        return joinPoint.proceed();
    } catch (Throwable e) {
        return null;  // ❌ Exception suppressed
    }
}

// CORRECT - Let exception propagate
@Around("...")
public Object correct(ProceedingJoinPoint joinPoint) throws Throwable {
    return joinPoint.proceed();  // ✓ Exception propagates
}
```

---

## Quick Reference Cheat Sheet

| Annotation | Timing | Can Modify Input | Can Prevent | Use For |
|-----------|--------|-----------------|------------|---------|
| @Before | Before method | ✗ No | ✓ Yes | Validation |
| @After | After method (always) | ✗ No | ✗ No | Cleanup |
| @AfterReturning | After success | ✗ No | ✗ No | Processing results |
| @AfterThrowing | After exception | ✗ No | ✗ No | Error logging |
| @Around | Before & after | ✓ Yes | ✓ Yes | Caching, modification |

---

This reference covers the most common patterns you'll encounter when working with Spring Boot and AOP. For more details, refer to the main documentation files.

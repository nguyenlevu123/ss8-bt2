package com.example.ss8bt2.aspect;

import com.example.ss8bt2.entity.ErrorLog;
import com.example.ss8bt2.repository.ErrorLogRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

/**
 * Aspect for logging failures to database
 * Saves exception information to ErrorLog table when service methods throw exceptions
 */
@Aspect
@Component
public class FailureLoggingAspect {

    @Autowired
    private ErrorLogRepository errorLogRepository;

    /**
     * Log exceptions thrown by service methods to the database
     */
    @AfterThrowing(pointcut = "execution(* com.example.ss8bt2.service.TicketService.*(..))", throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex) {
        String methodName = joinPoint.getSignature().getName();
        String exceptionMessage = ex.getMessage() != null ? ex.getMessage() : ex.toString();

        System.out.println("Failure Logging Aspect:");
        System.out.println("  Method: " + methodName);
        System.out.println("  Exception: " + exceptionMessage);

        // Save error log to database
        ErrorLog errorLog = new ErrorLog(
                LocalDateTime.now(),
                methodName,
                exceptionMessage
        );

        try {
            errorLogRepository.save(errorLog);
            System.out.println("  Error logged to database successfully");
        } catch (Exception e) {
            System.err.println("  Failed to log error to database: " + e.getMessage());
        }
    }
}

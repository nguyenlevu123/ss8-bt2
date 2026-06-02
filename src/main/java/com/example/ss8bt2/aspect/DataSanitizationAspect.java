package com.example.ss8bt2.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import java.util.Arrays;

/**
 * Aspect for data sanitization
 * Sanitizes passenger name input by:
 * 1. Trimming whitespace
 * 2. Converting to uppercase
 */
@Aspect
@Component
public class DataSanitizationAspect {

    /**
     * Intercept bookTicket method and sanitize the passengerName parameter
     * The second parameter (index 1) is the passengerName
     */
    @Around("execution(* com.example.ss8bt2.service.TicketService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();

        // args[0] = flightNumber, args[1] = passengerName
        if (args.length >= 2 && args[1] != null) {
            String originalName = (String) args[1];
            String sanitizedName = originalName.trim().toUpperCase();

            System.out.println("Data Sanitization Aspect:");
            System.out.println("  Original passenger name: '" + originalName + "'");
            System.out.println("  Sanitized passenger name: '" + sanitizedName + "'");

            // Replace the original passenger name with sanitized version
            args[1] = sanitizedName;
        }

        // Proceed with the sanitized arguments
        return joinPoint.proceed(args);
    }
}

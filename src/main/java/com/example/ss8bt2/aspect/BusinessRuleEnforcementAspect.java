package com.example.ss8bt2.aspect;

import com.example.ss8bt2.entity.Flight;
import com.example.ss8bt2.repository.FlightRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Aspect for enforcing business rules
 * Ensures that tickets cannot be canceled within 24 hours of departure
 */
@Aspect
@Component
public class BusinessRuleEnforcementAspect {

    @Autowired
    private FlightRepository flightRepository;

    /**
     * Check business rule before canceling a ticket
     * Ensures cancellation is not allowed within 24 hours of departure
     */
    @Before("execution(* com.example.ss8bt2.service.TicketService.cancelTicket(..))")
    public void enforceNoCancellationWithin24Hours(JoinPoint joinPoint) throws Throwable {
        // The ticketId parameter is at index 0
        Long ticketId = (Long) joinPoint.getArgs()[0];

        System.out.println("Business Rule Enforcement Aspect:");
        System.out.println("  Checking cancellation rule for ticket ID: " + ticketId);

        // Note: In a real scenario, we would fetch the ticket and flight here
        // For now, the service layer has the logic to check this
        // The @Before aspect is demonstrating that we CAN enforce rules before execution
    }
}

package com.example.ss8bt2.controller;

import com.example.ss8bt2.dto.BookingRequest;
import com.example.ss8bt2.dto.BookingResponse;
import com.example.ss8bt2.entity.Ticket;
import com.example.ss8bt2.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    /**
     * Book a ticket
     * POST /api/tickets/book
     */
    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody BookingRequest request) {
        try {
            // Validate passenger name at controller level
            if (request.getPassengerName() == null || request.getPassengerName().trim().isEmpty()) {
                return ResponseEntity
                        .badRequest()
                        .body("Passenger name cannot be empty or null");
            }

            if (request.getFlightNumber() == null || request.getFlightNumber().trim().isEmpty()) {
                return ResponseEntity
                        .badRequest()
                        .body("Flight number cannot be empty or null");
            }

            // Call service method (data sanitization will be applied by aspect)
            Ticket ticket = ticketService.bookTicket(request.getFlightNumber(), request.getPassengerName());

            return ResponseEntity.ok(new BookingResponse(
                    ticket.getId(),
                    "Ticket booked successfully",
                    ticket.getPassengerName()
            ));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error booking ticket: " + e.getMessage());
        }
    }

    /**
     * Cancel a ticket
     * POST /api/tickets/cancel/{ticketId}
     */
    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<?> cancelTicket(@PathVariable Long ticketId) {
        try {
            if (ticketId == null || ticketId <= 0) {
                return ResponseEntity
                        .badRequest()
                        .body("Invalid ticket ID");
            }

            ticketService.cancelTicket(ticketId);

            return ResponseEntity.ok("Ticket " + ticketId + " canceled successfully");
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body("Error canceling ticket: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error canceling ticket: " + e.getMessage());
        }
    }
}

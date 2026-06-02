package com.example.ss8bt2.service;

import com.example.ss8bt2.entity.Flight;
import com.example.ss8bt2.entity.Ticket;
import com.example.ss8bt2.repository.FlightRepository;
import com.example.ss8bt2.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private TicketRepository ticketRepository;

    /**
     * Book a ticket for a passenger on a specific flight
     * @param flightNumber The flight number
     * @param passengerName The passenger name (will be sanitized by aspect)
     * @return The created ticket
     */
    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        // Validate passenger name at controller level, but check again here
        if (passengerName == null || passengerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name cannot be empty");
        }

        // Find the flight
        Flight flight = flightRepository.findByFlightNumber(flightNumber);
        if (flight == null) {
            throw new RuntimeException("Flight not found: " + flightNumber);
        }

        // Check available seats
        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No available seats for flight: " + flightNumber);
        }

        // Create and save the ticket
        Ticket ticket = new Ticket(passengerName, flight.getId(), "BOOKED");
        ticket = ticketRepository.save(ticket);

        // Decrease available seats
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        return ticket;
    }

    /**
     * Cancel a ticket
     * @param ticketId The ticket ID to cancel
     */
    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Ticket is already canceled");
        }

        // Get the flight to check departure time
        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Check if cancellation is allowed (will be checked by @Before aspect too)
        // This is the business logic that calculates the time difference
        long hoursUntilDeparture = java.time.temporal.ChronoUnit.HOURS.between(
                java.time.LocalDateTime.now(),
                flight.getDepartureTime()
        );

        if (hoursUntilDeparture < 24) {
            throw new RuntimeException("Cannot cancel ticket within 24 hours of departure. Hours remaining: " + hoursUntilDeparture);
        }

        // Cancel the ticket
        ticket.setStatus("CANCELED");
        ticketRepository.save(ticket);

        // Restore available seats
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);
    }
}

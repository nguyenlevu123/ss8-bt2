package com.example.ss8bt2.dto;

public class BookingResponse {
    private Long ticketId;
    private String message;
    private String passengerName;

    public BookingResponse() {}

    public BookingResponse(Long ticketId, String message, String passengerName) {
        this.ticketId = ticketId;
        this.message = message;
        this.passengerName = passengerName;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }
}

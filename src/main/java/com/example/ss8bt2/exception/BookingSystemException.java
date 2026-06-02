package com.example.ss8bt2.exception;

/**
 * Custom exception for booking system errors
 */
public class BookingSystemException extends RuntimeException {
    private String errorCode;
    private Object[] details;

    public BookingSystemException(String message) {
        super(message);
        this.errorCode = "UNKNOWN";
    }

    public BookingSystemException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public BookingSystemException(String errorCode, String message, Object[] details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Object[] getDetails() {
        return details;
    }
}

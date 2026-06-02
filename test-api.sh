#!/bin/bash

# Flight Booking System - Testing Script
# This script provides curl commands to test all endpoints

echo "=========================================="
echo "Flight Booking System - Testing"
echo "=========================================="
echo ""
echo "Base URL: http://localhost:8080/api/tickets"
echo ""

# Test 1: Successful booking with whitespace sanitization
echo "Test 1: Book ticket with whitespace (DATA SANITIZATION)"
echo "Request:"
echo 'POST /api/tickets/book'
echo '{ "flightNumber": "VN123", "passengerName": "  nguyen van a  " }'
echo ""
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN123", "passengerName": "  nguyen van a  "}'
echo ""
echo ""

# Test 2: Empty passenger name validation
echo "Test 2: Empty passenger name (CONTROLLER VALIDATION)"
echo "Request:"
echo 'POST /api/tickets/book'
echo '{ "flightNumber": "VN123", "passengerName": "" }'
echo ""
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN123", "passengerName": ""}'
echo ""
echo ""

# Test 3: Flight not found
echo "Test 3: Non-existent flight (FAILURE LOGGING)"
echo "Request:"
echo 'POST /api/tickets/book'
echo '{ "flightNumber": "INVALID", "passengerName": "John Doe" }'
echo ""
curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "INVALID", "passengerName": "John Doe"}'
echo ""
echo ""

# Test 4: Book a ticket successfully
echo "Test 4: Successful booking"
echo "Request:"
echo 'POST /api/tickets/book'
echo '{ "flightNumber": "VN456", "passengerName": "john doe" }'
echo ""
BOOKING_RESPONSE=$(curl -X POST http://localhost:8080/api/tickets/book \
  -H "Content-Type: application/json" \
  -d '{"flightNumber": "VN456", "passengerName": "john doe"}')
echo "$BOOKING_RESPONSE"
echo ""
TICKET_ID=$(echo "$BOOKING_RESPONSE" | grep -o '"ticketId":[0-9]*' | grep -o '[0-9]*')
echo "Ticket ID from response: $TICKET_ID"
echo ""
echo ""

# Test 5: Cancel ticket within 24 hours (Business Rule)
echo "Test 5: Cancel ticket within 24 hours (BUSINESS RULE - SHOULD FAIL)"
echo "Request:"
echo 'POST /api/tickets/cancel/1 (Flight VN789 departs in 6 hours)'
echo ""
curl -X POST http://localhost:8080/api/tickets/cancel/1 \
  -H "Content-Type: application/json"
echo ""
echo ""

# Test 6: Cancel ticket after 24 hours (Success)
echo "Test 6: Cancel ticket after 24 hours (SHOULD SUCCEED)"
echo "Request:"
echo "POST /api/tickets/cancel/$TICKET_ID (Flight VN456 departs in 72 hours)"
echo ""
if [ ! -z "$TICKET_ID" ]; then
  curl -X POST http://localhost:8080/api/tickets/cancel/$TICKET_ID \
    -H "Content-Type: application/json"
else
  echo "Could not extract ticket ID from previous response"
fi
echo ""
echo ""

echo "=========================================="
echo "Testing Complete!"
echo "=========================================="
echo ""
echo "To check error logs in database:"
echo "SELECT * FROM flight_booking.error_logs ORDER BY timestamp DESC;"

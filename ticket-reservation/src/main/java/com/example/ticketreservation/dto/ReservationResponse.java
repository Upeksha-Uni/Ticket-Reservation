package com.example.ticketreservation.dto;

import com.example.ticketreservation.model.ReservationStatus;

public record ReservationResponse(
        String id,
        String reservationCode,
        String customer,
        String eventId,
        String eventName,
        int seats,
        double amount,
        ReservationStatus status
) {
}

package com.example.ticketreservation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReservationRequest(
        @NotBlank(message = "Event ID is required")
        String eventId,

        @NotNull(message = "Seats is required")
        @Min(value = 1, message = "Seats must be between 1 and 10")
        @Max(value = 10, message = "Seats must be between 1 and 10")
        Integer seats
) {
}

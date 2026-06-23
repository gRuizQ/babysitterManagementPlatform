package com.babysitter.platform.dto.booking;

import com.babysitter.platform.model.BookingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public final class BookingDtos {

    private BookingDtos() {
    }

    public record BookingRequest(
        @NotBlank String babysitterId,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        String notes
    ) {
    }

    public record BookingResponse(
        String id,
        String familyId,
        String babysitterId,
        BookingStatus status,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        String notes,
        boolean completionConfirmed,
        Instant createdAt,
        Instant updatedAt
    ) {
    }
}
